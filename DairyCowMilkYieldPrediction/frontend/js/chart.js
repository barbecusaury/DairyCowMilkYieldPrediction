// 图表类
class Chart {
    constructor(containerId) {
        this.chart = echarts.init(document.getElementById(containerId));
        this.initChart();
    }

    // 初始化图表
    initChart() {
        const option = {
            backgroundColor: 'transparent',
            textStyle: {
                color: '#ffffff'
            },
            animation: false,
            grid: {
                top: 40,
                right: 30,
                bottom: 40,
                left: 60
            },
            xAxis: {
                type: 'category',
                data: CONFIG.CHART_CONFIG.months,
                axisLine: {
                    lineStyle: {
                        color: CONFIG.CHART_CONFIG.colors.line.end
                    }
                }
            },
            yAxis: {
                type: 'value',
                name: '产奶量等级',
                min: 0,
                max: 2,
                axisLabel: {
                    formatter: function(value) {
                        return ['劣', '良', '优'][value];
                    }
                }
            },
            series: [{
                data: [0, 0, 0, 0, 0, 0, 0],
                type: 'line',
                smooth: true,
                lineStyle: {
                    color: {
                        type: 'linear',
                        x: 0,
                        y: 0,
                        x2: 1,
                        y2: 0,
                        colorStops: [{
                            offset: 0,
                            color: CONFIG.CHART_CONFIG.colors.line.start
                        }, {
                            offset: 1,
                            color: CONFIG.CHART_CONFIG.colors.line.end
                        }]
                    },
                    width: 3
                },
                itemStyle: {
                    color: CONFIG.CHART_CONFIG.colors.line.start
                },
                areaStyle: {
                    color: {
                        type: 'linear',
                        x: 0,
                        y: 0,
                        x2: 0,
                        y2: 1,
                        colorStops: [{
                            offset: 0,
                            color: CONFIG.CHART_CONFIG.colors.area.start
                        }, {
                            offset: 1,
                            color: CONFIG.CHART_CONFIG.colors.area.end
                        }]
                    }
                }
            }]
        };

        this.chart.setOption(option);
    }

    // 更新图表数据
    updateData(data) {
        this.chart.setOption({
            series: [{
                data: data
            }]
        });
    }

    // 调整图表大小
    resize() {
        this.chart.resize();
    }

    // 销毁图表实例
    dispose() {
        this.chart.dispose();
    }
}

// 监听窗口大小变化，调整图表大小
window.addEventListener('resize', () => {
    const chartInstance = document.querySelector('#chart')?._echarts_instance_;
    if (chartInstance) {
        echarts.getInstanceById(chartInstance).resize();
    }
}); 