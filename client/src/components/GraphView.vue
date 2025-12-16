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
          color: '#fff',
          fontSize: 14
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
            // Gradient or specific colors can be set in data processing
            color: '#00f2ea',
            shadowBlur: 10,
            shadowColor: 'rgba(0, 242, 234, 0.5)'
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
      id: String(n.id),
      name: n.title,
      // Map other properties if needed
      symbolSize: n.weight ? n.weight * 2 : 30, // Dynamic size
      originalData: n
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
});

onMounted(() => {
  initChart();
});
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
