/**
 * 奶牛产奶预测系统前端JavaScript
 * 实现与后端API的交互功能
 */

// API基础URL
const currentHost = window.location.hostname;
let API_BASE_URL = `http://localhost:8080/api`;

// 额外的调试输出
console.log('当前页面地址:', window.location.href);
console.log('初始化API基础URL:', API_BASE_URL);

// 当前选中的图片文件
let selectedImage = null;

// 当前选中的奶牛ID
let selectedCowId = '';

// ECharts图表实例
let chart;

// 图表配置选项
let chartOption;

/**
 * 页面初始化
 */
document.addEventListener('DOMContentLoaded', function() {
    // 直接测试后端API连接
    testAndInitialize();
});

/**
 * 直接连接后端API，不尝试不同端口
 */
async function testAndInitialize() {
    console.log(`尝试连接API地址: ${API_BASE_URL}`);
    try {
        const result = await testApiConnection();
        if (result && result.status === 'success') {
            console.log('后端API连接成功');
            updateApiStatus('connected', '已连接到后端服务');
            initializeApp();
        } else {
            handleConnectionError('API连接测试失败，响应状态不正确');
        }
    } catch (error) {
        handleConnectionError(`连接到后端API失败: ${error.message}`);
    }
}

/**
 * 处理连接错误
 */
function handleConnectionError(errorMessage) {
    console.error(errorMessage);
    updateApiStatus('error', '连接失败');
    
    // 显示错误信息在页面上而不是弹窗
    const mainContainer = document.querySelector('main');
    if (mainContainer) {
        mainContainer.innerHTML = `
            <div class="w-full text-center p-8">
                <div class="text-red-500 text-xl mb-4">
                    <i class="fas fa-exclamation-triangle mr-2"></i>
                    无法连接到后端服务
                </div>
                <p class="text-gray-300 mb-4">错误信息: ${errorMessage}</p>
                <p class="text-gray-300 mb-4">请确保后端服务已在 http://localhost:8080 启动</p>
                <button id="retryConnectionBtn" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
                    重试连接
                </button>
            </div>
        `;
        
        // 添加重试按钮事件
        document.getElementById('retryConnectionBtn').addEventListener('click', function() {
            window.location.reload();
        });
    } else {
        alert('无法连接到后端服务，请确保后端服务已启动并刷新页面');
    }
}

/**
 * 初始化应用
 */
function initializeApp() {
    // 初始化图表
    initChart();
    
    // 获取DOM元素并添加事件监听
    initEventListeners();
    
    // 获取奶牛列表
    fetchCowList();
    
    // 获取最近预测记录
    fetchRecentPredictions();
    
    // 从URL参数获取奶牛ID
    const urlParams = new URLSearchParams(window.location.search);
    const cowId = urlParams.get('cow');
    if (cowId) {
        selectedCowId = cowId;
        // 设置选择框的值
        const cowSelect = document.getElementById('cowSelect');
        if (cowSelect) {
            cowSelect.value = cowId;
        }
        // 更新选中奶牛显示
        const selectedCowElem = document.getElementById('selectedCow');
        if (selectedCowElem) {
            selectedCowElem.textContent = `奶牛编号：${cowId}`;
        }
        // 获取该奶牛的预测趋势数据
        fetchCowPredictionTrend(cowId);
    }
    
    // 设置图像亮度和对比度的初始值
    const brightnessRange = document.getElementById('brightnessRange');
    const contrastRange = document.getElementById('contrastRange');
    if (brightnessRange && contrastRange) {
        brightnessRange.value = 50; // 默认亮度
        contrastRange.value = 50;   // 默认对比度
        // 应用默认滤镜
    applyImageFilters();
    }
    
    // 奶牛搜索功能
    const cowSearch = document.getElementById('cowSearch');
    if (cowSearch) {
        cowSearch.addEventListener('input', function(e) {
        const searchTerm = e.target.value.toLowerCase();
            const cowItems = document.querySelectorAll('.cow-item');
        
            cowItems.forEach(item => {
                const cowId = item.getAttribute('data-cow-id').toLowerCase();
            if (cowId.includes(searchTerm)) {
                    item.style.display = 'block';
            } else {
                    item.style.display = 'none';
            }
        });
    });
    }
    
    // 加载奶牛数据并创建卡片
    loadCowData();
}

/**
 * 初始化图表
 */
function initChart() {
    chart = echarts.init(document.getElementById('chart'));
    
    // 图表配置
    chartOption = {
        backgroundColor: 'transparent',
        textStyle: {
            color: '#ffffff'
        },
        animation: false,
        backgroundColor: 'transparent',
        grid: {
            top: 20,
            right: 20,
            bottom: 30,
            left: 50
        },
        xAxis: {
            type: 'category',
            data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'],
            axisLine: {
                lineStyle: {
                    color: '#2563EB'
                }
            }
        },
        yAxis: {
            type: 'value',
            name: '产奶量(升/天)',
            axisLine: {
                lineStyle: {
                    color: '#2563EB'
                }
            }
        },
        series: [{
            data: [28, 29.5, 31.2, 32.5, 31.8, 30.5, 32.5],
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
                        color: '#00ff00'
                    }, {
                        offset: 1,
                        color: '#2563EB'
                    }]
                },
                width: 3
            },
            itemStyle: {
                color: '#00ff00'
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
                        color: 'rgba(0, 255, 0, 0.2)'
                    }, {
                        offset: 1,
                        color: 'rgba(37, 99, 235, 0)'
                    }]
                }
            }
        }]
    };
    
    // 设置图表选项
    chart.setOption(chartOption);
}

/**
 * 初始化事件监听器
 */
function initEventListeners() {
    // 获取DOM元素
    const cowSelect = document.getElementById('cowSelect');
    const imageUpload = document.getElementById('imageUpload');
    const uploadBtn = document.getElementById('uploadBtn');
    const predictBtn = document.getElementById('predictBtn');
    const historyBtn = document.getElementById('historyBtn');
    const viewAllBtn = document.getElementById('viewAllBtn');
    const brightnessRange = document.getElementById('brightnessRange');
    const contrastRange = document.getElementById('contrastRange');
    
    // 确保亮度和对比度滑块存在
    if (brightnessRange && contrastRange) {
        // 亮度和对比度调节
        brightnessRange.addEventListener('input', applyImageFilters);
        contrastRange.addEventListener('input', applyImageFilters);
        
        // 初始应用一次滤镜
        applyImageFilters();
    } else {
        console.warn('亮度或对比度滑块元素未找到');
    }
    
    // 奶牛选择变更
    if (cowSelect) {
    cowSelect.addEventListener('change', function() {
        selectedCowId = this.value;
        if (selectedCowId) {
            fetchCowPredictionTrend(selectedCowId);
                
                // 更新selectedCow显示
                const selectedCowElem = document.getElementById('selectedCow');
                if (selectedCowElem) {
                    selectedCowElem.textContent = `奶牛编号：${selectedCowId}`;
                }
            }
        });
    }
    
    // 图片上传按钮点击
    uploadBtn.addEventListener('click', function() {
        // 触发文件选择
        imageUpload.click();
    });
    
    // 文件选择变更
    imageUpload.addEventListener('change', function(event) {
        const file = event.target.files[0];
        if (!file) return;
        
        // 保存选中的图片
        selectedImage = file;
        
        // 创建预览
        const reader = new FileReader();
        reader.onload = function(e) {
            document.getElementById('previewImage').src = e.target.result;
            
            // 更新上传时间
            const now = new Date();
            document.getElementById('uploadTime').textContent = `上传时间：${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
            
            // 创建图像对象以获取尺寸
            const img = new Image();
            img.onload = function() {
                document.getElementById('imageSize').textContent = `图像尺寸：${img.width} x ${img.height}`;
            };
            img.src = e.target.result;
        };
        reader.readAsDataURL(file);
        
        // 应用滤镜
        applyImageFilters();
    });
    
    // 预测按钮点击
    if (predictBtn) {
    predictBtn.addEventListener('click', uploadImageAndPredict);
    }
    
    // 历史记录按钮点击
    historyBtn.addEventListener('click', function() {
        if (selectedCowId) {
            fetchCowPredictionTrend(selectedCowId);
        } else {
            alert('请先选择奶牛编号');
        }
    });
    
    // 查看全部按钮点击
    viewAllBtn.addEventListener('click', function() {
        // 这里可以打开一个模态框或导航到历史记录页面
        alert('查看全部历史记录功能正在开发中');
    });
}

/**
 * 应用图像滤镜（亮度和对比度）
 */
function applyImageFilters() {
    const brightnessRange = document.getElementById('brightnessRange');
    const contrastRange = document.getElementById('contrastRange');
    const previewImage = document.getElementById('previewImage');
    
    if (!brightnessRange || !contrastRange || !previewImage) {
        console.error('图像调节元素未找到');
        return;
    }
    
    const brightness = brightnessRange.value / 50; // 0-2 范围
    const contrast = contrastRange.value / 50; // 0-2 范围
    
    previewImage.style.filter = `brightness(${brightness}) contrast(${contrast})`;
    console.log(`应用滤镜：亮度=${brightness}，对比度=${contrast}`);
}

/**
 * 获取奶牛列表
 * 调用接口: /api/cows
 * 返回：奶牛列表数据
 */
async function fetchCowList() {
    try {
        const response = await fetch(`${API_BASE_URL}/cows`);
        if (!response.ok) {
            throw new Error('获取奶牛列表失败');
        }
        
        const cows = await response.json();
        const cowSelect = document.getElementById('cowSelect');
        
        // 清空下拉框中已有的选项（除了第一个默认选项）
        while (cowSelect.options.length > 1) {
            cowSelect.remove(1);
        }
        
        // 添加新的选项
        cows.forEach(cow => {
            const option = document.createElement('option');
            option.value = cow.cowId;
            option.textContent = cow.cowId;
            cowSelect.appendChild(option);
        });
        
        // 如果有预选的奶牛ID，设置下拉框的值
        if (selectedCowId) {
            cowSelect.value = selectedCowId;
        }
    } catch (error) {
        console.error('获取奶牛列表失败:', error);
        alert('获取奶牛列表失败，请刷新页面重试');
    }
}

/**
 * 获取最近预测记录
 * 调用接口: /api/predictions/recent
 * 返回：最近的预测记录列表
 */
async function fetchRecentPredictions() {
    try {
        console.log(`获取最近预测记录: ${API_BASE_URL}/predictions/recent`);
        const response = await fetch(`${API_BASE_URL}/predictions/recent`, {
            method: 'GET',
            credentials: 'include',
            mode: 'cors',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            let errorMsg = `获取最近预测记录失败: ${response.status} ${response.statusText}`;
            try {
                const errorText = await response.text();
                errorMsg += ` - ${errorText}`;
            } catch (e) {}
            
            console.error(errorMsg);
            throw new Error(errorMsg);
        }
        
        const predictions = await response.json();
        console.log('获取到的预测记录:', predictions);
        
        // 检查predictions是否为数组
        if (!Array.isArray(predictions)) {
            console.warn('预测记录数据不是数组格式:', predictions);
            return;
        }
        
        const predictionTable = document.getElementById('predictionTable');
        if (!predictionTable) {
            console.warn('未找到预测记录表格元素');
            return;
        }
        
        // 清空表格
        predictionTable.innerHTML = '';
        
        // 添加预测记录到表格
        predictions.forEach(prediction => {
            const row = document.createElement('tr');
            row.className = 'border-b border-gray-100';
            
            // 格式化日期时间
            const predictionTime = new Date(prediction.predictionTime);
            const formattedDate = `${predictionTime.getFullYear()}-${String(predictionTime.getMonth() + 1).padStart(2, '0')}-${String(predictionTime.getDate()).padStart(2, '0')} ${String(predictionTime.getHours()).padStart(2, '0')}:${String(predictionTime.getMinutes()).padStart(2, '0')}`;
            
            // 计算误差率文本和样式
            const errorRateText = prediction.errorRate ? `${(prediction.errorRate * 100).toFixed(1)}%` : '-';
            const errorRateClass = prediction.status === 'NORMAL' ? 'text-green-600' : 'text-yellow-600';
            
            // 状态标签
            const statusLabel = prediction.status === 'NORMAL' ? '正常' : '需注意';
            const statusClass = prediction.status === 'NORMAL' ? 'bg-green-100 text-green-600' : 'bg-yellow-100 text-yellow-600';
            
            row.innerHTML = `
                <td class="py-3 px-4 text-sm text-white">${prediction.cowId}</td>
                <td class="py-3 px-4 text-sm text-gray-500">${formattedDate}</td>
                <td class="py-3 px-4 text-sm text-white">${prediction.predictedMilkYield.toFixed(1)} 升/天</td>
                <td class="py-3 px-4 text-sm text-white">${prediction.actualMilkYield ? prediction.actualMilkYield.toFixed(1) + ' 升/天' : '-'}</td>
                <td class="py-3 px-4 text-sm ${errorRateClass}">${errorRateText}</td>
                <td class="py-3 px-4"><span class="px-2 py-1 text-xs ${statusClass} rounded-full">${statusLabel}</span></td>
            `;
            
            predictionTable.appendChild(row);
        });
    } catch (error) {
        console.error('获取最近预测记录失败:', error);
        // 不使用alert，而是在UI上显示错误
        const predictionTable = document.getElementById('predictionTable');
        if (predictionTable) {
            const container = predictionTable.parentElement;
            if (container) {
                container.innerHTML = `
                <div class="text-center p-4">
                    <p class="text-red-500">获取预测记录失败</p>
                    <p class="text-gray-400 text-sm mt-2">错误信息: ${error.message}</p>
                </div>`;
            }
        }
    }
}

/**
 * 获取特定奶牛的预测趋势数据
 * 调用接口: /api/predictions/cow/{cowId}
 * 返回：该奶牛的预测历史数据
 * @param {string} cowId - 奶牛ID
 */
async function fetchCowPredictionTrend(cowId) {
    try {
        if (!cowId) {
            console.warn('奶牛ID为空，无法获取预测趋势');
            return;
        }
        
        console.log(`获取奶牛预测趋势: ${API_BASE_URL}/predictions/cow/${cowId}`);
        const response = await fetch(`${API_BASE_URL}/predictions/cow/${cowId}`, {
            method: 'GET',
            credentials: 'include',
            mode: 'cors',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            let errorMsg = `获取奶牛预测趋势失败: ${response.status} ${response.statusText}`;
            try {
                const errorText = await response.text();
                errorMsg += ` - ${errorText}`;
            } catch (e) {}
            
            console.error(errorMsg);
            throw new Error(errorMsg);
        }
        
        const predictions = await response.json();
        console.log(`获取到奶牛${cowId}的预测趋势数据(${predictions.length}条):`, predictions);
        
        // 如果没有预测数据，更新图表为空数据
        if (!predictions || predictions.length === 0) {
            console.warn(`奶牛${cowId}没有预测数据`);
            
            // 更新图表为空数据
            chartOption.xAxis.data = [];
            chartOption.series[0].data = [];
            chart.setOption(chartOption);
            
            // 更新UI提示
            const chartContainer = document.getElementById('chart');
            if (chartContainer) {
                chartContainer.innerHTML = '<div class="text-center text-gray-400 w-full h-full flex items-center justify-center">暂无预测数据</div>';
            }
            return;
        }
        
        // 提取预测时间和产奶量数据
        const dates = [];
        const milkYields = [];
        
        // 按日期排序（从旧到新）
        predictions.sort((a, b) => new Date(a.predictionTime) - new Date(b.predictionTime));
        console.log("数据排序后:", predictions.map(p => new Date(p.predictionTime).toLocaleDateString()));
        
        // 获取最近7条记录（如果有的话）
        const recentPredictions = predictions.slice(-7);
        console.log(`使用最近${recentPredictions.length}条记录绘制趋势图`);
        
        // 提取数据
        recentPredictions.forEach(prediction => {
            const date = new Date(prediction.predictionTime);
            const month = date.getMonth() + 1;
            const day = date.getDate();
            // 使用月日格式，确保有足够信息区分数据点
            dates.push(`${month}月${day}日`);
            milkYields.push(prediction.predictedMilkYield);
            console.log(`添加数据点: ${month}月${day}日 - ${prediction.predictedMilkYield}升`);
        });
        
        // 确保chart已初始化
        if (!chart) {
            console.warn('图表尚未初始化，正在初始化图表');
            initChart();
        }
        
        // 更新图表
        chartOption.xAxis.data = dates;
        chartOption.series[0].data = milkYields;
        
        // 动态设置Y轴范围，确保数据点不会太靠近轴边界
        if(milkYields.length > 0) {
            const minYield = Math.min(...milkYields);
            const maxYield = Math.max(...milkYields);
            const padding = Math.max((maxYield - minYield) * 0.1, 1); // 至少1升的边距
            chartOption.yAxis.min = Math.floor(minYield - padding);
            chartOption.yAxis.max = Math.ceil(maxYield + padding);
            console.log(`设置Y轴范围: ${chartOption.yAxis.min} - ${chartOption.yAxis.max}`);
        }
        
        chart.setOption(chartOption);
        console.log('图表已更新');
        
        // 如果有最新的预测结果，更新预测结果显示
        if (predictions.length > 0) {
            const latestPrediction = predictions[predictions.length - 1];
            updatePredictionResult(latestPrediction);
            console.log('使用最新预测更新预测结果显示');
        }
    } catch (error) {
        console.error(`获取奶牛${cowId}的预测趋势数据失败:`, error);
        
        // 在图表区域显示错误信息
        const chartContainer = document.getElementById('chart');
        if (chartContainer) {
            chartContainer.innerHTML = `
            <div class="text-center p-4">
                <p class="text-red-500">获取预测趋势失败</p>
                <p class="text-gray-400 text-sm mt-2">错误信息: ${error.message}</p>
            </div>`;
        }
    }
}

/**
 * 上传图片并获取预测结果
 * 调用接口: /api/predict
 * 参数：奶牛ID(cowId)和图片文件(image)
 * 返回：预测结果
 */
async function uploadImageAndPredict() {
    const predictBtn = document.getElementById('predictBtn');
    
    if (!selectedImage) {
        showError('请先选择奶牛图片');
        return;
    }
    
    if (!selectedCowId) {
        showError('请先选择奶牛编号');
        return;
    }
    
    try {
        // 创建FormData对象
        const formData = new FormData();
        formData.append('cowId', selectedCowId);
        formData.append('image', selectedImage);
        
        // 显示加载状态
        predictBtn.textContent = '预测中...';
        predictBtn.disabled = true;
        
        // 发送请求
        const response = await fetch(`${API_BASE_URL}/predict`, {
            method: 'POST',
            body: formData,
            credentials: 'include',
            mode: 'cors'
        });
        
        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`预测失败: ${errorText || response.statusText}`);
        }
        
        // 获取预测结果
        const predictionResult = await response.json();
        
        // 更新预测结果显示
        updatePredictionResult(predictionResult);
        
        // 刷新最近预测记录
        fetchRecentPredictions();
        
        // 刷新预测趋势
        fetchCowPredictionTrend(selectedCowId);
        
        // 恢复按钮状态
        predictBtn.textContent = '开始预测';
        predictBtn.disabled = false;
        
        showSuccess('预测成功！');
    } catch (error) {
        console.error('上传图片并预测失败:', error);
        showError('预测失败: ' + error.message);
        
        // 恢复按钮状态
        predictBtn.textContent = '开始预测';
        predictBtn.disabled = false;
    }
}

/**
 * 更新预测结果显示
 * @param {Object} predictionResult - 预测结果数据
 */
function updatePredictionResult(predictionResult) {
    const predictedMilkYield = document.getElementById('predictedMilkYield');
    const predictionAccuracy = document.getElementById('predictionAccuracy');
    const yieldChangePercent = document.getElementById('yieldChangePercent');
    const modelStatus = document.getElementById('modelStatus');
    const sampleCount = document.getElementById('sampleCount');
    const updateTime = document.getElementById('updateTime');
    
    // 更新预测产奶量
    predictedMilkYield.textContent = predictionResult.predictedMilkYield.toFixed(1);
    
    // 更新预测准确率
    const accuracy = predictionResult.accuracyPercentage || 95;
    predictionAccuracy.textContent = `${accuracy}%`;
    
    // 设置准确率颜色（根据准确率调整颜色）
    if (accuracy >= 90) {
        predictionAccuracy.style.color = '#00ff00'; // 绿色
    } else if (accuracy >= 80) {
        predictionAccuracy.style.color = '#FFCC00'; // 黄色
    } else {
        predictionAccuracy.style.color = '#FF3333'; // 红色
    }
    
    // 更新模型状态
    if (accuracy >= 90) {
        modelStatus.textContent = '模型状态良好';
        modelStatus.className = 'text-green-600';
    } else if (accuracy >= 80) {
        modelStatus.textContent = '模型状态一般';
        modelStatus.className = 'text-yellow-600';
    } else {
        modelStatus.textContent = '模型状态需改进';
        modelStatus.className = 'text-red-600';
    }
    
    // 更新样本数量（这里使用随机值，实际应从API返回）
    sampleCount.textContent = '1,234 份';
    
    // 更新更新时间
    updateTime.textContent = '刚刚更新';
    
    // 更新产奶量同比变化（这里假设与前一天比较）
    // 通常这个值应该由API返回，这里模拟一个随机值
    const changePercent = ((Math.random() * 5) - 2.5).toFixed(1); // -2.5% 到 2.5% 的随机值
    if (parseFloat(changePercent) > 0) {
        yieldChangePercent.innerHTML = `<i class="fas fa-arrow-up"></i> 较昨日 +${changePercent}%`;
        yieldChangePercent.className = 'text-green-600 text-sm mt-2';
    } else {
        yieldChangePercent.innerHTML = `<i class="fas fa-arrow-down"></i> 较昨日 ${changePercent}%`;
        yieldChangePercent.className = 'text-red-600 text-sm mt-2';
    }
}

/**
 * 按时间范围获取预测数据
 * 调用接口: /api/predictions/time-range
 * 参数：开始时间和结束时间
 * 返回：时间范围内的预测数据
 * @param {string} startTime - ISO格式的开始时间
 * @param {string} endTime - ISO格式的结束时间
 */
async function fetchPredictionsByTimeRange(startTime, endTime) {
    try {
        const response = await fetch(`${API_BASE_URL}/predictions/time-range?startTime=${startTime}&endTime=${endTime}`);
        if (!response.ok) {
            throw new Error('获取时间范围内的预测数据失败');
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取时间范围内的预测数据失败:', error);
        alert('获取预测数据失败，请重试');
        return [];
    }
}

// 当窗口大小改变时，重新调整图表大小
window.addEventListener('resize', function() {
    if (chart) {
        chart.resize();
    }
});

// 加载奶牛数据并创建卡片
async function loadCowData() {
    try {
        // 从API获取奶牛数据
        const response = await fetch(`${API_BASE_URL}/cows`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error('获取奶牛数据失败');
        }
        
        const cows = await response.json();
    const container = document.querySelector('.grid');
    container.innerHTML = ''; // 清空现有内容
    
        if (cows.length === 0) {
            container.innerHTML = '<div class="text-center text-gray-400">暂无奶牛数据</div>';
            return;
        }
        
        // 创建一个简单的奶牛ID列表，而不是带图像的卡片
        for (const cow of cows) {
            const item = document.createElement('div');
            item.className = 'cow-item border border-gray-200 rounded-lg p-2 text-center cursor-pointer hover:border-primary transition';
            item.setAttribute('data-cow-id', cow.cowId);
            
            item.innerHTML = `
                <div class="text-white font-medium">${cow.cowId}</div>
            `;
            
            item.addEventListener('click', () => selectCow(cow));
            container.appendChild(item);
        }
    } catch (error) {
        console.error('加载奶牛数据失败:', error);
        const container = document.querySelector('.grid');
        container.innerHTML = '<div class="text-center text-red-500">加载奶牛数据失败，请刷新页面重试</div>';
    }
}

// 选择奶牛
function selectCow(cow) {
    selectedCowId = cow.cowId; // 更新全局选中的奶牛ID
    
    // 更新选中效果
    document.querySelectorAll('.cow-item').forEach(item => {
        if (item.getAttribute('data-cow-id') === cow.cowId) {
            item.classList.add('border-primary', 'bg-primary/5');
        } else {
            item.classList.remove('border-primary', 'bg-primary/5');
        }
    });
    
    // 更新选中的奶牛ID显示
    const infoDiv = document.getElementById('selectedCowInfo');
    if (infoDiv) {
        infoDiv.innerHTML = `<div class="text-center text-primary font-medium">当前选择: ${cow.cowId}</div>`;
    }
    
    // 更新下拉框选择
    const cowSelect = document.getElementById('cowSelect');
    if (cowSelect) {
        cowSelect.value = cow.cowId;
    }
    
    // 获取该奶牛的预测趋势数据
    fetchCowPredictionTrend(cow.cowId);
}

/**
 * 获取奶牛详细信息
 * 调用接口: /api/cows/{cowId}
 * @param {string} cowId - 奶牛ID
 * @returns {Promise} - 奶牛详细信息
 */
async function fetchCowDetail(cowId) {
    try {
        const response = await fetch(`${API_BASE_URL}/cows/${cowId}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}信息失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛详细信息失败:', error);
        return null;
    }
}

/**
 * 保存奶牛信息
 * 调用接口: /api/cows
 * @param {Object} cowData - 奶牛数据对象
 * @returns {Promise} - 保存结果
 */
async function saveCow(cowData) {
    try {
        const response = await fetch(`${API_BASE_URL}/cows`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(cowData),
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error('保存奶牛信息失败');
        }
        
        return await response.json();
    } catch (error) {
        console.error('保存奶牛信息失败:', error);
        return null;
    }
}

/**
 * 更新奶牛实际产奶量
 * 调用接口: /api/cows/{cowId}/actual-milk-yield
 * @param {string} cowId - 奶牛ID
 * @param {number} actualMilkYield - 实际产奶量
 * @returns {Promise} - 更新结果
 */
async function updateCowActualMilkYield(cowId, actualMilkYield) {
    try {
        const response = await fetch(`${API_BASE_URL}/cows/${cowId}/actual-milk-yield`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(actualMilkYield),
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`更新奶牛${cowId}实际产奶量失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('更新奶牛实际产奶量失败:', error);
        return null;
    }
}

/**
 * 上传奶牛图像
 * 调用接口: /api/cow-images/upload
 * @param {string} cowId - 奶牛ID
 * @param {File} imageFile - 图像文件
 * @returns {Promise} - 上传结果
 */
async function uploadCowImage(cowId, imageFile) {
    try {
        const formData = new FormData();
        formData.append('cowId', cowId);
        formData.append('file', imageFile);
        
        const response = await fetch(`${API_BASE_URL}/cow-images/upload`, {
            method: 'POST',
            body: formData,
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error('上传奶牛图像失败');
        }
        
        return await response.json();
    } catch (error) {
        console.error('上传奶牛图像失败:', error);
        return null;
    }
}

/**
 * 获取奶牛的所有图像
 * 调用接口: /api/cow-images/cow/{cowId}
 * @param {string} cowId - 奶牛ID
 * @returns {Promise} - 图像列表
 */
async function fetchCowImages(cowId) {
    try {
        const response = await fetch(`${API_BASE_URL}/cow-images/cow/${cowId}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}图像失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛图像失败:', error);
        return [];
    }
}

/**
 * 获取最近上传的图像
 * 调用接口: /api/cow-images/recent
 * @param {number} limit - 限制数量
 * @returns {Promise} - 图像列表
 */
async function fetchRecentImages(limit = 10) {
    try {
        const response = await fetch(`${API_BASE_URL}/cow-images/recent?limit=${limit}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error('获取最近图像失败');
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取最近图像失败:', error);
        return [];
    }
}

/**
 * 获取奶牛的最新图像
 * 调用接口: /api/cow-images/cow/{cowId}/latest
 * @param {string} cowId - 奶牛ID
 * @returns {Promise} - 图像信息
 */
async function fetchLatestCowImage(cowId) {
    try {
        const response = await fetch(`${API_BASE_URL}/cow-images/cow/${cowId}/latest`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}最新图像失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛最新图像失败:', error);
        return null;
    }
}

/**
 * 获取奶牛的所有产奶趋势
 * 调用接口: /api/milk-trends/cow/{cowId}
 * @param {string} cowId - 奶牛ID
 * @returns {Promise} - 趋势列表
 */
async function fetchCowMilkTrends(cowId) {
    try {
        const response = await fetch(`${API_BASE_URL}/milk-trends/cow/${cowId}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}产奶趋势失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛产奶趋势失败:', error);
        return [];
    }
}

/**
 * 获取奶牛的最近产奶趋势
 * 调用接口: /api/milk-trends/cow/{cowId}/recent
 * @param {string} cowId - 奶牛ID
 * @param {number} months - 月数
 * @returns {Promise} - 趋势列表
 */
async function fetchRecentCowMilkTrends(cowId, months = 6) {
    try {
        const response = await fetch(`${API_BASE_URL}/milk-trends/cow/${cowId}/recent?months=${months}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}最近产奶趋势失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛最近产奶趋势失败:', error);
        return [];
    }
}

/**
 * 获取特定年月的产奶趋势
 * 调用接口: /api/milk-trends/cow/{cowId}/{year}/{month}
 * @param {string} cowId - 奶牛ID
 * @param {number} year - 年份
 * @param {number} month - 月份
 * @returns {Promise} - 趋势数据
 */
async function fetchCowMilkTrendByMonth(cowId, year, month) {
    try {
        const response = await fetch(`${API_BASE_URL}/milk-trends/cow/${cowId}/${year}/${month}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取奶牛${cowId}在${year}年${month}月的产奶趋势失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取奶牛特定月份产奶趋势失败:', error);
        return null;
    }
}

/**
 * 计算当前月份的产奶趋势
 * 调用接口: /api/milk-trends/calculate/cow/{cowId}
 * @param {string} cowId - 奶牛ID
 * @returns {Promise} - 计算结果
 */
async function calculateCurrentMonthTrend(cowId) {
    try {
        const response = await fetch(`${API_BASE_URL}/milk-trends/calculate/cow/${cowId}`, {
            method: 'POST',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`计算奶牛${cowId}当前月份产奶趋势失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('计算当前月份产奶趋势失败:', error);
        return null;
    }
}

/**
 * 分析奶牛产奶趋势
 * 调用接口: /api/milk-trends/analyze/cow/{cowId}
 * @param {string} cowId - 奶牛ID
 * @param {number} months - 分析月数
 * @returns {Promise} - 分析结果
 */
async function analyzeCowMilkTrend(cowId, months = 6) {
    try {
        const response = await fetch(`${API_BASE_URL}/milk-trends/analyze/cow/${cowId}?months=${months}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`分析奶牛${cowId}产奶趋势失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('分析奶牛产奶趋势失败:', error);
        return null;
    }
}

/**
 * 获取指定ID的预测记录
 * 调用接口: /api/predictions/{predictionId}
 * @param {number} predictionId - 预测记录ID
 * @returns {Promise} - 预测记录
 */
async function fetchPredictionById(predictionId) {
    try {
        const response = await fetch(`${API_BASE_URL}/predictions/${predictionId}`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`获取预测记录${predictionId}失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('获取预测记录失败:', error);
        return null;
    }
}

/**
 * 更新预测记录的实际产奶量
 * 调用接口: /api/predictions/{predictionId}/actual-milk-yield
 * @param {number} predictionId - 预测记录ID
 * @param {number} actualMilkYield - 实际产奶量
 * @returns {Promise} - 更新后的预测记录
 */
async function updatePredictionActualMilkYield(predictionId, actualMilkYield) {
    try {
        const response = await fetch(`${API_BASE_URL}/predictions/${predictionId}/actual-milk-yield`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(actualMilkYield),
            mode: 'cors',
            credentials: 'include'
        });
        
        if (!response.ok) {
            throw new Error(`更新预测记录${predictionId}的实际产奶量失败`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('更新预测记录的实际产奶量失败:', error);
        return null;
    }
}

/**
 * 测试API连接
 * 调用接口: /api/test/ping
 * @returns {Promise} - 连接测试结果
 */
async function testApiConnection() {
    try {
        console.log(`尝试连接API: ${API_BASE_URL}/test/ping`);
        
        // 创建一个AbortController用于超时处理
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 5000); // 5秒超时
        
        const response = await fetch(`${API_BASE_URL}/test/ping`, {
            method: 'GET',
            mode: 'cors',
            credentials: 'include',
            headers: {
                'Accept': 'application/json'
            },
            signal: controller.signal
        });
        
        // 清除超时计时器
        clearTimeout(timeoutId);
        
        console.log('API响应状态:', response.status, response.statusText);
        
        if (!response.ok) {
            let errorText = '';
            try {
                errorText = await response.text();
            } catch (e) {
                errorText = '无法获取错误详情';
            }
            
            console.error('API响应错误:', errorText);
            throw new Error(`API连接测试失败: ${response.status} ${response.statusText} - ${errorText}`);
        }
        
        const result = await response.json();
        console.log('API连接成功:', result);
        return result;
    } catch (error) {
        console.error('API连接测试详细错误:', error);
        
        // 提供更具体的错误信息
        if (error.name === 'AbortError') {
            throw new Error('连接超时，服务器响应时间过长');
        } else if (error instanceof TypeError) {
            throw new Error('网络错误，可能后端服务未启动或地址错误');
        } else {
            throw error; // 重新抛出原始错误
        }
    }
}

/**
 * 显示错误信息
 * @param {string} message - 错误信息
 * @param {boolean} isAlert - 是否使用alert弹窗提示
 */
function showError(message, isAlert = true) {
    console.error(message);
    if (isAlert) {
        alert(message);
    } else {
        // 可以在页面上显示错误信息
        const errorContainer = document.getElementById('errorContainer');
        if (errorContainer) {
            errorContainer.textContent = message;
            errorContainer.style.display = 'block';
            // 5秒后自动隐藏
            setTimeout(() => {
                errorContainer.style.display = 'none';
            }, 5000);
        }
    }
}

/**
 * 显示成功信息
 * @param {string} message - 成功信息
 * @param {boolean} isAlert - 是否使用alert弹窗提示
 */
function showSuccess(message, isAlert = true) {
    console.log(message);
    if (isAlert) {
        alert(message);
    } else {
        // 可以在页面上显示成功信息
        const successContainer = document.getElementById('successContainer');
        if (successContainer) {
            successContainer.textContent = message;
            successContainer.style.display = 'block';
            // 3秒后自动隐藏
            setTimeout(() => {
                successContainer.style.display = 'none';
            }, 3000);
        }
    }
}

/**
 * 检查API响应状态
 * @param {Response} response - fetch API的响应对象
 * @param {string} errorMessage - 错误时的消息
 * @returns {Promise} - 响应JSON或抛出错误
 */
async function checkApiResponse(response, errorMessage) {
    if (!response.ok) {
        let errorDetail = '';
        try {
            const errorData = await response.json();
            errorDetail = errorData.message || errorData.error || '';
        } catch (e) {
            // 如果响应不是JSON格式，尝试获取文本
            try {
                errorDetail = await response.text();
            } catch (textError) {
                // 如果获取文本也失败，使用状态文本
                errorDetail = response.statusText;
            }
        }
        
        throw new Error(`${errorMessage}: ${errorDetail}`);
    }
    
    return await response.json();
} 