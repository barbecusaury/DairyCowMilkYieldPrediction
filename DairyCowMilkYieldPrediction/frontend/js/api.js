// API调用类
class API {
    // 获取奶牛列表
    static async getCowList() {
        try {
            const response = await fetch(`${CONFIG.API_BASE_URL}${CONFIG.API_ENDPOINTS.GET_COW_LIST}`);
            if (!response.ok) throw new Error('获取奶牛列表失败');
            return await response.json();
        } catch (error) {
            console.error('获取奶牛列表错误:', error);
            throw error;
        }
    }

    // 获取单个奶牛详情
    static async getCowDetails(cowId) {
        try {
            const url = `${CONFIG.API_BASE_URL}${CONFIG.API_ENDPOINTS.GET_COW_DETAILS.replace(':id', cowId)}`;
            const response = await fetch(url);
            if (!response.ok) throw new Error('获取奶牛详情失败');
            return await response.json();
        } catch (error) {
            console.error('获取奶牛详情错误:', error);
            throw error;
        }
    }

    // 上传奶牛图片
    static async uploadImage(cowId, imageFile) {
        try {
            const formData = new FormData();
            formData.append('image', imageFile);
            formData.append('cowId', cowId);

            const response = await fetch(`${CONFIG.API_BASE_URL}${CONFIG.API_ENDPOINTS.UPLOAD}`, {
                method: 'POST',
                body: formData
            });

            if (!response.ok) throw new Error('上传图片失败');
            return await response.json();
        } catch (error) {
            console.error('上传图片错误:', error);
            throw error;
        }
    }

    // 开始预测
    static async startPrediction(cowId, imageData) {
        try {
            const response = await fetch(`${CONFIG.API_BASE_URL}${CONFIG.API_ENDPOINTS.PREDICT}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    cowId,
                    imageData
                })
            });

            if (!response.ok) throw new Error('预测失败');
            return await response.json();
        } catch (error) {
            console.error('预测错误:', error);
            throw error;
        }
    }

    // 获取预测历史记录
    static async getPredictionHistory(cowId = null) {
        try {
            let url = `${CONFIG.API_BASE_URL}${CONFIG.API_ENDPOINTS.GET_PREDICTION_HISTORY}`;
            if (cowId) url += `?cowId=${cowId}`;

            const response = await fetch(url);
            if (!response.ok) throw new Error('获取预测历史失败');
            return await response.json();
        } catch (error) {
            console.error('获取预测历史错误:', error);
            throw error;
        }
    }
} 