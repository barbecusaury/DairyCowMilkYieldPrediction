// 系统配置
const CONFIG = {
    // API配置
    API_BASE_URL: 'http://localhost:8080/api',
    API_ENDPOINTS: {
        PREDICT: '/predict',
        UPLOAD: '/upload',
        GET_COW_LIST: '/cows',
        GET_COW_DETAILS: '/cows/:id',
        GET_PREDICTION_HISTORY: '/predictions'
    },

    // 产奶量等级配置
    MILK_LEVELS: {
        EXCELLENT: {
            name: '优',
            range: '9000升/年以上',
            minValue: 9000,
            color: '#00ff00'
        },
        GOOD: {
            name: '良',
            range: '5000~9000升/年',
            minValue: 5000,
            color: '#ffff00'
        },
        POOR: {
            name: '劣',
            range: '5000升/年以下',
            minValue: 0,
            color: '#ff0000'
        }
    },

    // 图表配置
    CHART_CONFIG: {
        months: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'],
        colors: {
            line: {
                start: '#00ff00',
                end: '#2563EB'
            },
            area: {
                start: 'rgba(0, 255, 0, 0.2)',
                end: 'rgba(37, 99, 235, 0)'
            }
        }
    },

    // 图像处理配置
    IMAGE_PROCESSING: {
        brightness: {
            min: 0,
            max: 200,
            default: 100
        },
        contrast: {
            min: 0,
            max: 200,
            default: 100
        }
    },

    // 状态图标配置
    STATUS_ICONS: {
        GOOD: 'fas fa-check-circle',
        WARNING: 'fas fa-exclamation-circle',
        ERROR: 'fas fa-times-circle'
    },

    // 本地存储键名
    STORAGE_KEYS: {
        SELECTED_COW: 'selectedCow',
        IMAGE_SETTINGS: 'imageSettings',
        LAST_UPDATE: 'lastUpdate'
    }
}; 