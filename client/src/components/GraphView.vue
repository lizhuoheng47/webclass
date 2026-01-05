<script setup>
import { onMounted, ref, watch } from 'vue';
import * as echarts from 'echarts';

const chartContainer = ref(null);
let chartInstance = null;

const props = defineProps({
  graphData: Object,
  isRadial: Boolean
});

const emit = defineEmits(['nodeClick', 'linkClick']);

const initChart = () => {
  if (!chartContainer.value) return;
  
  chartInstance = echarts.init(chartContainer.value);
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      formatter: (params) => {
        if (params.dataType === 'node') {
          return `${params.data.title}<br/>${params.data.content || '无描述'}`;
        }
        return `连接: ${params.data.source} -> ${params.data.target}`;
      }
    },
    series: [
      {
        type: 'graph',
        layout: 'force',
        data: [],
        links: [],
        roam: true,
        label: {
          show: true,
          position: 'right',
          color: '#2c3e50',
          fontSize: 14,
          fontWeight: 'bold'
        },
        force: {
          repulsion: props.isRadial ? 200 : 400,
          edgeLength: props.isRadial ? 120 : 80,
          gravity: 0.1
        },
        lineStyle: {
          color: '#007aff',
          curveness: 0.2,
          opacity: 0.5,
          width: 2
        },
        itemStyle: {
            color: '#007aff',
            shadowBlur: 10,
            shadowColor: 'rgba(0, 122, 255, 0.4)'
        },
        emphasis: {
          focus: 'adjacency',
          lineStyle: { width: 4 }
        }
      }
    ]
  };
  
  chartInstance.setOption(option);
  
  chartInstance.on('click', (params) => {
    if (params.dataType === 'node') {
      emit('nodeClick', params.data);
    } else if (params.dataType === 'edge') {
      emit('linkClick', params.data);
    }
  });
  
  window.addEventListener('resize', () => chartInstance.resize());
};

watch(() => [props.graphData, props.isRadial], ([newData, isRadialMode]) => {
  if (chartInstance && newData && newData.nodes) {
    const width = chartContainer.value.clientWidth;
    const height = chartContainer.value.clientHeight;

    // Transform data for ECharts
    const nodes = newData.nodes.map(n => {
      const nodeObj = {
        ...n,
        id: String(n.id),
        name: n.title ? n.title.replace(/(\*\*|__)(.*?)\1/g, '$2') // Bold
                               .replace(/(\*|_)(.*?)\1/g, '$2')     // Italic
                               .replace(/`([^`]+)`/g, '$1')         // Code
                               .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1') // Link
                               .replace(/[#]+\s/g, '')              // Header
                               : 'Untitled',
        symbolSize: n.type === 'notebook' ? 50 : (n.weight ? n.weight * 2 + 20 : 30),
      };

      // In Radial mode, fix the notebook node at center
      if (isRadialMode && n.type === 'notebook') {
        nodeObj.x = width / 2;
        nodeObj.y = height / 2;
        nodeObj.fixed = true;
        nodeObj.itemStyle = {
           color: '#ff9500', // Orange for central notebook
           shadowColor: 'rgba(255, 149, 0, 0.6)'
        };
      }
      return nodeObj;
    });
    
    const links = newData.links.map(l => ({
      id: l.id, // Pass ID for deletion
      source: String(l.source),
      target: String(l.target),
      lineStyle: {
         type: l.type === 'structure' ? 'dashed' : 'solid',
         opacity: l.type === 'structure' ? 0.3 : 0.8,
         width: 4 // Make it easier to click
      }
    }));
    
    chartInstance.setOption({
      series: [{
        data: nodes,
        links: links,
        force: {
          repulsion: isRadialMode ? 250 : 400,
          edgeLength: isRadialMode ? 150 : 80
        }
      }]
    });
  }
}, { deep: true, immediate: true });

onMounted(() => {
  initChart();
});

const highlightNode = (nodeId) => {
    if (!chartInstance) return;
    chartInstance.dispatchAction({
        type: 'focusNodeAdjacency',
        seriesIndex: 0,
        dataIndex: props.graphData.nodes.findIndex(n => n.id == nodeId)
    });
};

defineExpose({ highlightNode });
</script>

<template>
  <div ref="chartContainer" class="chart-container"></div>
</template>

<style scoped>
.chart-container {
  width: 100%;
  height: 100%;
}
</style>
