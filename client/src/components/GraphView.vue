<script setup>
import { onMounted, ref, watch } from 'vue';
import * as echarts from 'echarts';

const chartContainer = ref(null);
let chartInstance = null;

const props = defineProps({
  graphData: Object
});

const emit = defineEmits(['nodeClick']);

const initChart = () => {
  if (!chartContainer.value) return;
  
  chartInstance = echarts.init(chartContainer.value);
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {},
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
          color: '#2c3e50', // Dark text
          fontSize: 14,
          fontWeight: 'bold'
        },
        force: {
          repulsion: 400,
          edgeLength: 80,
          gravity: 0.1
        },
        lineStyle: {
          color: 'source',
          curveness: 0.3,
          opacity: 0.7
        },
        itemStyle: {
            color: '#007aff', // Darker blue for light theme
            shadowBlur: 10,
            shadowColor: 'rgba(0, 122, 255, 0.5)'
        }
      }
    ]
  };
  
  chartInstance.setOption(option);
  
  chartInstance.on('click', (params) => {
    if (params.dataType === 'node') {
      emit('nodeClick', params.data);
    }
  });
  
  window.addEventListener('resize', () => chartInstance.resize());
};

watch(() => props.graphData, (newData) => {
  if (chartInstance && newData && newData.nodes) {
    // Transform data for ECharts
    const nodes = newData.nodes.map(n => ({
      ...n, // Spread all properties (content, type, etc.)
      id: String(n.id),
      name: n.title,
      symbolSize: n.weight ? n.weight * 2 : 30, // Dynamic size
    }));
    
    const links = newData.links.map(l => ({
      source: String(l.sourceId),
      target: String(l.targetId)
    }));
    
    chartInstance.setOption({
      series: [{
        data: nodes,
        links: links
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
