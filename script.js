// 全局变量，存储待办事项列表
let todos = [];
let currentFilter = 'all';
let isMobile = /iPhone|iPad|iPod|Android/i.test(navigator.userAgent);

// DOM元素
const todoInput = document.getElementById('todoInput');
const addButton = document.getElementById('addButton');
const todoList = document.getElementById('todoList');
const itemCount = document.getElementById('itemCount');
const clearCompleted = document.getElementById('clearCompleted');
const filterButtons = {
    all: document.getElementById('allFilter'),
    active: document.getElementById('activeFilter'),
    completed: document.getElementById('completedFilter')
};

// 初始化应用
function init() {
    // 从本地存储加载待办事项
    loadTodos();
    // 渲染待办事项列表
    renderTodos();
    // 添加事件监听器
    addEventListeners();
}

// 从本地存储加载待办事项
function loadTodos() {
    try {
        // 尝试使用Capacitor的Storage API（如果可用）
        if (window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.Storage) {
            window.Capacitor.Plugins.Storage.get({
                key: 'todos'
            }).then(result => {
                if (result.value) {
                    todos = JSON.parse(result.value);
                    renderTodos();
                }
            }).catch(error => {
                console.error('Capacitor Storage API 加载失败:', error);
                // 降级到localStorage
                fallbackLoadTodos();
            });
        } else {
            // 降级到localStorage
            fallbackLoadTodos();
        }
    } catch (error) {
        console.error('加载待办事项失败:', error);
        todos = [];
    }
}

// 降级到localStorage加载
function fallbackLoadTodos() {
    try {
        const savedTodos = localStorage.getItem('todos');
        if (savedTodos) {
            todos = JSON.parse(savedTodos);
        }
        renderTodos();
    } catch (error) {
        console.error('localStorage加载失败:', error);
        todos = [];
    }
}

// 保存待办事项到本地存储
function saveTodos() {
    try {
        // 尝试使用Capacitor的Storage API（如果可用）
        if (window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.Storage) {
            window.Capacitor.Plugins.Storage.set({
                key: 'todos',
                value: JSON.stringify(todos)
            }).catch(error => {
                console.error('Capacitor Storage API 保存失败:', error);
                // 降级到localStorage
                fallbackSaveTodos();
            });
        } else {
            // 降级到localStorage
            fallbackSaveTodos();
        }
    } catch (error) {
        console.error('保存待办事项失败:', error);
    }
}

// 降级到localStorage保存
function fallbackSaveTodos() {
    try {
        localStorage.setItem('todos', JSON.stringify(todos));
    } catch (error) {
        console.error('localStorage保存失败:', error);
    }
}

// 添加事件监听器
function addEventListeners() {
    // 添加待办事项按钮点击/触摸事件
    const addEvent = isMobile ? 'touchstart' : 'click';
    addButton.addEventListener(addEvent, addTodo, { passive: true });
    
    // 输入框回车事件
    todoInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            addTodo();
        }
    });
    
    // 清除已完成按钮点击/触摸事件
    clearCompleted.addEventListener(addEvent, clearCompletedTodos, { passive: true });
    
    // 过滤器按钮点击/触摸事件
    filterButtons.all.addEventListener(addEvent, () => setFilter('all'), { passive: true });
    filterButtons.active.addEventListener(addEvent, () => setFilter('active'), { passive: true });
    filterButtons.completed.addEventListener(addEvent, () => setFilter('completed'), { passive: true });
    
    // 防止iOS橡皮筋效果
    if (isMobile) {
        document.addEventListener('touchmove', (e) => {
            // 在滚动元素内部允许滚动，否则阻止默认行为
            const target = e.target;
            if (!target.closest('.todo-list') && !target.closest('input')) {
                e.preventDefault();
            }
        }, { passive: false });
    }
    
    // 监听窗口大小变化，优化布局
    window.addEventListener('resize', () => {
        // 可以在这里添加响应式调整逻辑
    });
}

// 添加新的待办事项
function addTodo() {
    const text = todoInput.value.trim();
    if (text) {
        const newTodo = {
            id: Date.now(), // 使用时间戳作为唯一ID
            text,
            completed: false,
            createdAt: new Date().toISOString()
        };
        
        todos.push(newTodo);
        saveTodos();
        renderTodos();
        
        // 清空输入框
        todoInput.value = '';
    }
}

// 删除待办事项
function deleteTodo(id) {
    todos = todos.filter(todo => todo.id !== id);
    saveTodos();
    renderTodos();
}

// 切换待办事项完成状态
function toggleTodo(id) {
    todos = todos.map(todo => {
        if (todo.id === id) {
            return { ...todo, completed: !todo.completed };
        }
        return todo;
    });
    saveTodos();
    renderTodos();
}

// 设置过滤器
function setFilter(filter) {
    currentFilter = filter;
    
    // 更新过滤器按钮样式
    Object.keys(filterButtons).forEach(key => {
        if (key === filter) {
            filterButtons[key].classList.add('active');
        } else {
            filterButtons[key].classList.remove('active');
        }
    });
    
    renderTodos();
}

// 清除已完成的待办事项
function clearCompletedTodos() {
    todos = todos.filter(todo => !todo.completed);
    saveTodos();
    renderTodos();
}

// 过滤待办事项
function getFilteredTodos() {
    switch (currentFilter) {
        case 'active':
            return todos.filter(todo => !todo.completed);
        case 'completed':
            return todos.filter(todo => todo.completed);
        default:
            return todos;
    }
}

// 更新待办事项数量显示
function updateItemCount() {
    const activeCount = todos.filter(todo => !todo.completed).length;
    itemCount.textContent = `${activeCount} 个待办事项`;
    
    // 更新清除已完成按钮状态
    const hasCompleted = todos.some(todo => todo.completed);
    clearCompleted.disabled = !hasCompleted;
}

// 渲染待办事项列表
function renderTodos() {
    // 清空列表
    todoList.innerHTML = '';
    
    const filteredTodos = getFilteredTodos();
    
    // 如果没有待办事项，显示空状态消息
    if (filteredTodos.length === 0) {
        const emptyMessage = document.createElement('li');
        emptyMessage.className = 'empty-message';
        emptyMessage.textContent = todos.length === 0 
            ? '暂无待办事项，开始添加吧！' 
            : `没有${currentFilter === 'active' ? '进行中' : '已完成'}的待办事项`;
        todoList.appendChild(emptyMessage);
    } else {
        // 创建待办事项元素
        filteredTodos.forEach(todo => {
            const todoItem = document.createElement('li');
            todoItem.className = `todo-item ${todo.completed ? 'completed' : ''}`;
            todoItem.dataset.id = todo.id;
            
            // 创建复选框
            const checkbox = document.createElement('input');
            checkbox.type = 'checkbox';
            checkbox.className = 'todo-checkbox';
            checkbox.checked = todo.completed;
            
            // 添加事件监听器
            const addEvent = isMobile ? 'touchstart' : 'change';
            checkbox.addEventListener(addEvent, () => toggleTodo(todo.id), { passive: addEvent !== 'change' });
            
            // 创建待办事项文本
            const textSpan = document.createElement('span');
            textSpan.className = `todo-text ${todo.completed ? 'completed' : ''}`;
            textSpan.textContent = todo.text;
            
            // 创建删除按钮
            const deleteButton = document.createElement('button');
            deleteButton.className = 'delete-btn';
            deleteButton.textContent = '删除';
            
            // 为移动设备添加长按确认功能
            if (isMobile) {
                let longPressTimer;
                
                deleteButton.addEventListener('touchstart', () => {
                    longPressTimer = setTimeout(() => {
                        if (window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.Dialog) {
                            // 使用Capacitor的对话框API
                            window.Capacitor.Plugins.Dialog.confirm({
                                title: '确认删除',
                                message: '确定要删除这个待办事项吗？',
                                okButtonTitle: '删除',
                                cancelButtonTitle: '取消'
                            }).then(result => {
                                if (result.value) {
                                    deleteTodo(todo.id);
                                }
                            });
                        } else {
                            // 降级到浏览器确认框
                            if (confirm('确定要删除这个待办事项吗？')) {
                                deleteTodo(todo.id);
                            }
                        }
                    }, 500); // 长按时间阈值
                }, { passive: true });
                
                // 取消长按
                deleteButton.addEventListener('touchend', () => {
                    clearTimeout(longPressTimer);
                }, { passive: true });
                
                deleteButton.addEventListener('touchmove', () => {
                    clearTimeout(longPressTimer);
                }, { passive: true });
            } else {
                // 桌面端直接删除
                deleteButton.addEventListener('click', () => deleteTodo(todo.id), { passive: true });
            }
            
            // 组装待办事项元素
            todoItem.appendChild(checkbox);
            todoItem.appendChild(textSpan);
            todoItem.appendChild(deleteButton);
            
            // 为移动设备添加滑动手势支持
            if (isMobile) {
                let startX, moveX;
                todoItem.addEventListener('touchstart', (e) => {
                    startX = e.touches[0].clientX;
                    todoItem.style.transition = 'none';
                }, { passive: true });
                
                todoItem.addEventListener('touchmove', (e) => {
                    moveX = e.touches[0].clientX;
                    const diffX = moveX - startX;
                    if (diffX < 0 && diffX > -100) { // 向左滑动最多100px
                        todoItem.style.transform = `translateX(${diffX}px)`;
                    }
                }, { passive: true });
                
                todoItem.addEventListener('touchend', () => {
                    todoItem.style.transition = 'transform 0.3s ease';
                    if (moveX && (startX - moveX) > 50) { // 滑动距离超过50px
                        todoItem.style.transform = 'translateX(-80px)'; // 显示删除按钮
                    } else {
                        todoItem.style.transform = 'translateX(0)';
                    }
                }, { passive: true });
            }
            
            todoList.appendChild(todoItem);
        });
    }
    
    // 更新待办事项数量
    updateItemCount();
}

// 初始化应用函数
function initApp() {
    // 从本地存储加载待办事项
    loadTodos();
    // 添加事件监听器
    addEventListeners();
    // 注意：渲染函数现在会在loadTodos完成后调用
}

// 根据环境选择合适的初始化方式
if (window.Capacitor) {
    // 在Capacitor环境中，等待deviceready事件
    document.addEventListener('deviceready', initApp);
} else {
    // 在Web环境中，等待DOM加载完成
    document.addEventListener('DOMContentLoaded', initApp);
}

// 添加页面可见性变化监听器，确保应用在恢复时正确更新
document.addEventListener('visibilitychange', () => {
    if (!document.hidden) {
        // 页面变为可见时刷新数据
        const savedTodos = localStorage.getItem('todos');
        if (savedTodos) {
            const parsedTodos = JSON.parse(savedTodos);
            if (JSON.stringify(parsedTodos) !== JSON.stringify(todos)) {
                todos = parsedTodos;
                renderTodos();
            }
        }
    }
});