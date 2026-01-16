// 页面导航逻辑
document.addEventListener('DOMContentLoaded', function() {
    const navItems = document.querySelectorAll('.nav-item');
    const pages = document.querySelectorAll('.page');
    const pageTitle = document.getElementById('page-title');

    // 导航切换
    navItems.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            
            // 移除所有active类
            navItems.forEach(nav => nav.classList.remove('active'));
            pages.forEach(page => page.classList.remove('active'));
            
            // 添加active类到当前项
            this.classList.add('active');
            
            // 显示对应页面
            const pageName = this.dataset.page;
            const targetPage = document.getElementById(`${pageName}-page`);
            if (targetPage) {
                targetPage.classList.add('active');
            }
            
            // 更新页面标题
            const titles = {
                'dashboard': '仪表盘',
                'users': '用户管理',
                'payments': '支付记录',
                'stats': '数据统计',
                'settings': '系统设置'
            };
            pageTitle.textContent = titles[pageName] || '管理后台';
        });
    });

    // 刷新按钮
    const refreshBtn = document.querySelector('.refresh-btn');
    refreshBtn.addEventListener('click', function() {
        this.style.transform = 'rotate(360deg)';
        setTimeout(() => {
            this.style.transform = 'rotate(0deg)';
        }, 500);
        
        // 显示提示
        showNotification('数据已刷新', 'success');
        
        // 这里可以调用API刷新数据
        loadDashboardData();
    });

    // 退出登录
    const logoutBtn = document.querySelector('.logout-btn');
    logoutBtn.addEventListener('click', function() {
        if (confirm('确定要退出登录吗?')) {
            showNotification('已退出登录', 'info');
            // 这里可以添加实际的登出逻辑
        }
    });

    // 初始化加载仪表盘数据
    loadDashboardData();
});

// 加载仪表盘数据
function loadDashboardData() {
    // 模拟数据 - 实际应用中应该从后端API获取
    const mockData = {
        totalUsers: '1,234',
        totalRevenue: 'KSh 45,678',
        onlineDevices: '89',
        todayOrders: '156'
    };

    // 更新统计卡片
    document.getElementById('total-users').textContent = mockData.totalUsers;
    document.getElementById('total-revenue').textContent = mockData.totalRevenue;
    document.getElementById('online-devices').textContent = mockData.onlineDevices;
    document.getElementById('today-orders').textContent = mockData.todayOrders;

    console.log('📊 仪表盘数据已加载');
    console.log('💡 提示: 连接后端API后将显示真实数据');
    console.log('🔗 后端API端点:');
    console.log('   - POST /admin/totalStat - 总体统计');
    console.log('   - POST /admin/dailyStatList - 每日统计');
    console.log('   - POST /admin/realtimeStatList - 实时统计');
}

// 显示通知
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 1rem 1.5rem;
        background: ${type === 'success' ? '#10b981' : type === 'error' ? '#ef4444' : '#3b82f6'};
        color: white;
        border-radius: 0.5rem;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        z-index: 1000;
        animation: slideIn 0.3s ease;
    `;
    
    document.body.appendChild(notification);
    
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 300);
    }, 3000);
}

// API调用示例函数
const AdminAPI = {
    baseURL: 'http://localhost:8081/admin',
    
    // 管理员登录
    async login(username, password) {
        try {
            const response = await fetch(`${this.baseURL}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username, password })
            });
            return await response.json();
        } catch (error) {
            console.error('登录失败:', error);
            showNotification('登录失败: 无法连接到后端服务器', 'error');
        }
    },
    
    // 获取总体统计
    async getTotalStat() {
        try {
            const response = await fetch(`${this.baseURL}/totalStat`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });
            return await response.json();
        } catch (error) {
            console.error('获取统计数据失败:', error);
            showNotification('无法连接到后端服务器', 'error');
        }
    },
    
    // 获取用户列表
    async getUserList(pageNum = 1, pageSize = 10) {
        try {
            const response = await fetch(`${this.baseURL}/userList`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ pageNum, pageSize })
            });
            return await response.json();
        } catch (error) {
            console.error('获取用户列表失败:', error);
            showNotification('无法连接到后端服务器', 'error');
        }
    },
    
    // 获取支付列表
    async getPaymentList(pageNum = 1, pageSize = 10) {
        try {
            const response = await fetch(`${this.baseURL}/paymentList`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ pageNum, pageSize })
            });
            return await response.json();
        } catch (error) {
            console.error('获取支付列表失败:', error);
            showNotification('无法连接到后端服务器', 'error');
        }
    },
    
    // 获取每日统计列表
    async getDailyStatList(startDate, endDate) {
        try {
            const response = await fetch(`${this.baseURL}/dailyStatList`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ startDate, endDate })
            });
            return await response.json();
        } catch (error) {
            console.error('获取每日统计失败:', error);
            showNotification('无法连接到后端服务器', 'error');
        }
    },
    
    // 更新免费试用设置
    async updateFreeTrial(duration, enabled) {
        try {
            const response = await fetch(`${this.baseURL}/updateFreeTrial`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ duration, enabled })
            });
            return await response.json();
        } catch (error) {
            console.error('更新设置失败:', error);
            showNotification('无法连接到后端服务器', 'error');
        }
    }
};

// 控制台输出API使用说明
console.log('%c🌐 ET Net Hotspot 管理后台', 'font-size: 20px; font-weight: bold; color: #3b82f6;');
console.log('%c📚 API使用说明', 'font-size: 16px; font-weight: bold; color: #8b5cf6;');
console.log('');
console.log('可用的API方法:');
console.log('  AdminAPI.login(username, password) - 管理员登录');
console.log('  AdminAPI.getTotalStat() - 获取总体统计');
console.log('  AdminAPI.getUserList(pageNum, pageSize) - 获取用户列表');
console.log('  AdminAPI.getPaymentList(pageNum, pageSize) - 获取支付列表');
console.log('  AdminAPI.getDailyStatList(startDate, endDate) - 获取每日统计');
console.log('  AdminAPI.updateFreeTrial(duration, enabled) - 更新免费试用设置');
console.log('');
console.log('%c⚠️ 注意: 需要后端服务器运行在 http://localhost:8081', 'color: #f59e0b;');
console.log('');
console.log('示例用法:');
console.log('  AdminAPI.getTotalStat().then(data => console.log(data));');
