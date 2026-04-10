// QuickRecorder 主 JavaScript 文件

// 全局变量
let isTextModified = false;
let currentDate = new Date();

// DOM 元素
const elements = {
    currentDate: document.getElementById('current-date'),
    marqueeText: document.getElementById('marquee-text'),
    randomQuoteBtn: document.getElementById('random-quote-btn'),
    statsBtn: document.getElementById('stats-btn'),
    yearHeatmapBtn: document.getElementById('year-heatmap-btn'),
    addContentBtn: document.getElementById('add-content-btn'),
    addTimeBtn: document.getElementById('add-time-btn'),
    storageBtn: document.getElementById('storage-btn'),
    colorBtn: document.getElementById('color-btn'),
    quoteBtn: document.getElementById('quote-btn'),
    switchTextBtn: document.getElementById('switch-text-btn'),
    closeBtn: document.getElementById('close-btn'),
    searchPanel: document.getElementById('search-panel'),
    searchField: document.getElementById('search-field'),
    searchBtn: document.getElementById('search-btn'),
    prevBtn: document.getElementById('prev-btn'),
    nextBtn: document.getElementById('next-btn'),
    clearBtn: document.getElementById('clear-btn'),
    toggleSearchBtn: document.getElementById('toggle-search-btn'),
    textEditor: document.getElementById('text-editor'),
    saveEditBtn: document.getElementById('save-edit-btn'),
    todoContent: document.getElementById('todo-content'),
    todoDate: document.getElementById('todo-date'),
    addTodoBtn: document.getElementById('add-todo-btn'),
    editTodoBtn: document.getElementById('edit-todo-btn'),
    deleteTodoBtn: document.getElementById('delete-todo-btn'),
    todoList: document.getElementById('todo-list'),
    daysLeft: document.getElementById('days-left'),
    modal: document.getElementById('modal'),
    modalTitle: document.getElementById('modal-title'),
    modalBody: document.getElementById('modal-body'),
    modalFooter: document.getElementById('modal-footer'),
    modalClose: document.getElementById('modal-close')
};

// 初始化页面
function init() {
    // 设置当前日期
    updateCurrentDate();
    
    // 设置默认待办日期为今天
    elements.todoDate.value = formatDateForInput(currentDate);
    
    // 绑定事件监听器
    bindEventListeners();
    
    // 加载初始数据
    loadInitialData();
}

// 更新当前日期
function updateCurrentDate() {
    const options = { month: '2-digit', day: '2-digit' };
    elements.currentDate.textContent = currentDate.toLocaleDateString('zh-CN', options);
}

// 格式化日期为输入框格式 (YYYY-MM-DD)
function formatDateForInput(date) {
    return date.toISOString().split('T')[0];
}

// 绑定事件监听器
function bindEventListeners() {
    // 顶部导航栏
    elements.randomQuoteBtn.addEventListener('click', showRandomQuote);
    
    // 左侧面板按钮
    elements.statsBtn.addEventListener('click', () => showStatsPanel(false));
    elements.yearHeatmapBtn.addEventListener('click', () => showStatsPanel(true));
    elements.addContentBtn.addEventListener('click', () => showAddContentDialog(null, null, null));
    elements.addTimeBtn.addEventListener('click', () => showAddTimeDialog(null, null, null));
    elements.storageBtn.addEventListener('click', showStorageSettingsDialog);
    elements.colorBtn.addEventListener('click', showColorSettingsDialog);
    elements.quoteBtn.addEventListener('click', showQuoteSettingsDialog);
    elements.switchTextBtn.addEventListener('click', showSwitchTextDialog);
    elements.closeBtn.addEventListener('click', closeApplication);
    
    // 搜索功能
    elements.toggleSearchBtn.addEventListener('click', toggleSearchPanel);
    elements.searchBtn.addEventListener('click', searchText);
    elements.searchField.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') searchText();
    });
    elements.prevBtn.addEventListener('click', goToPrevHighlight);
    elements.nextBtn.addEventListener('click', goToNextHighlight);
    elements.clearBtn.addEventListener('click', clearHighlights);
    
    // 文本编辑
    elements.textEditor.addEventListener('input', () => {
        isTextModified = true;
        elements.saveEditBtn.style.display = 'flex';
    });
    elements.saveEditBtn.addEventListener('click', saveEdit);
    
    // 待办事项
    elements.addTodoBtn.addEventListener('click', addTodoItem);
    elements.editTodoBtn.addEventListener('click', editSelectedTodo);
    elements.deleteTodoBtn.addEventListener('click', deleteSelectedTodo);
    
    // 模态框
    elements.modalClose.addEventListener('click', closeModal);
    elements.modal.addEventListener('click', (e) => {
        if (e.target === elements.modal) closeModal();
    });
}

// 加载初始数据
function loadInitialData() {
    // 从后端加载数据
    loadTextData();
    loadTodoItems();
    loadQuotes();
    loadCurrentDate();
}

// 加载当前日期
function loadCurrentDate() {
    sendRequest('api/date')
        .then(data => {
            if (data.success) {
                elements.currentDate.textContent = data.date;
            }
        });
}

// 加载文本数据
function loadTextData() {
    sendRequest('api/text')
        .then(data => {
            if (data.success) {
                elements.textEditor.value = data.content;
                isTextModified = false;
                elements.saveEditBtn.style.display = 'none';
            }
        });
}

// 加载待办事项
function loadTodoItems() {
    sendRequest('api/todo')
        .then(data => {
            if (data.success) {
                elements.todoList.value = data.data.join('\n');
                updateTodoDaysLeft();
            }
        });
}

// 加载语录
function loadQuotes() {
    sendRequest('api/quote')
        .then(data => {
            if (data.success) {
                elements.marqueeText.textContent = data.quote;
            }
        });
}

// 显示随机语录
function showRandomQuote() {
    loadQuotes();
}

// 显示统计面板
function showStatsPanel(isYearly) {
    // 调用后端API获取统计数据
    sendRequest(`api/stats?yearly=${isYearly}`, 'GET')
        .then(data => {
            if (data.success) {
                // 显示统计数据
                const statsData = data.data || [];
                const statsText = isYearly ? '年度热力图数据' : '统计面板数据';
                alert(`${statsText}: ${JSON.stringify(statsData)}`);
            } else {
                alert('获取统计数据失败: ' + data.message);
            }
        });
}

// 显示添加内容块对话框
function showAddContentDialog(date, key, content) {
    // 这里可以实现更复杂的添加内容块对话框
    // 暂时使用prompt获取内容，后续可以实现更复杂的对话框
    const newDate = prompt('请输入日期 (MM.dd):', date || elements.currentDate.textContent);
    if (newDate && newDate.trim()) {
        const newKey = prompt('请输入键:', key || '');
        if (newKey && newKey.trim()) {
            const newContent = prompt('请输入内容:', content || '');
            if (newContent && newContent.trim()) {
                // 调用后端API添加内容块
                sendRequest('api/content', 'POST', { 
                    date: newDate.trim(), 
                    key: newKey.trim(), 
                    content: newContent.trim() 
                })
                .then(data => {
                    if (data.success) {
                        alert('内容块已添加');
                        // 重新加载文本数据
                        loadTextData();
                    } else {
                        alert('添加失败: ' + data.message);
                    }
                });
            }
        }
    }
}

// 显示添加时间块对话框
function showAddTimeDialog(date, timeLabel, entry) {
    // 这里可以实现更复杂的添加时间块对话框
    // 暂时使用prompt获取内容，后续可以实现更复杂的对话框
    const newDate = prompt('请输入日期 (MM.dd):', date || elements.currentDate.textContent);
    if (newDate && newDate.trim()) {
        const newTimeLabel = prompt('请输入时间标签 (早上/中午/晚上):', timeLabel || '早上');
        if (newTimeLabel && newTimeLabel.trim()) {
            const newContent = prompt('请输入内容:', entry || '');
            if (newContent && newContent.trim()) {
                // 调用后端API添加时间块
                sendRequest('api/time', 'POST', { 
                    date: newDate.trim(), 
                    timeLabel: newTimeLabel.trim(), 
                    content: newContent.trim() 
                })
                .then(data => {
                    if (data.success) {
                        alert('时间块已添加');
                        // 重新加载文本数据
                        loadTextData();
                    } else {
                        alert('添加失败: ' + data.message);
                    }
                });
            }
        }
    }
}

// 显示存储设置对话框
function showStorageSettingsDialog() {
    // 这里可以实现更复杂的存储设置对话框
    // 暂时使用alert，后续可以实现更复杂的对话框
    alert('显示存储设置对话框');
}

// 显示颜色设置对话框
function showColorSettingsDialog() {
    // 这里可以实现更复杂的颜色设置对话框
    // 暂时使用alert，后续可以实现更复杂的对话框
    alert('显示颜色设置对话框');
}

// 显示语录设置对话框
function showQuoteSettingsDialog() {
    // 这里可以实现更复杂的语录设置对话框
    // 暂时使用alert，后续可以实现更复杂的对话框
    alert('显示语录设置对话框');
}

// 显示新建/切换文本对话框
function showSwitchTextDialog() {
    // 这里可以实现更复杂的新建/切换文本对话框
    // 暂时使用alert，后续可以实现更复杂的对话框
    alert('显示新建/切换文本对话框');
}

// 关闭应用
function closeApplication() {
    if (isTextModified) {
        if (confirm('您有未保存的修改，确定要关闭吗？')) {
            // 这里应该调用后端关闭方法
            window.close();
        }
    } else {
        // 这里应该调用后端关闭方法
        window.close();
    }
}

// 切换搜索面板显示
function toggleSearchPanel() {
    elements.searchPanel.style.display = elements.searchPanel.style.display === 'flex' ? 'none' : 'flex';
    if (elements.searchPanel.style.display === 'flex') {
        elements.searchField.focus();
    } else {
        clearHighlights();
    }
}

// 搜索文本
function searchText() {
    const searchText = elements.searchField.value.trim();
    if (!searchText) return;
    
    // 调用后端API搜索文本
    sendRequest(`api/search?q=${encodeURIComponent(searchText)}`, 'GET')
        .then(data => {
            if (data.success) {
                const count = data.count || 0;
                if (count > 0) {
                    alert(`找到 ${count} 个匹配项`);
                    // 这里可以实现更复杂的高亮功能
                } else {
                    alert('未找到匹配项');
                }
            } else {
                alert('搜索失败: ' + data.message);
            }
        });
}

// 跳转到上一个高亮
function goToPrevHighlight() {
    // 这里可以实现跳转到上一个高亮功能
    // 暂时使用alert，后续可以实现更复杂的功能
    alert('跳转到上一个高亮');
}

// 跳转到下一个高亮
function goToNextHighlight() {
    // 这里可以实现跳转到下一个高亮功能
    // 暂时使用alert，后续可以实现更复杂的功能
    alert('跳转到下一个高亮');
}

// 清除高亮
function clearHighlights() {
    // 清除搜索框内容
    elements.searchField.value = '';
    // 这里可以实现更复杂的清除高亮功能
}

// 保存编辑
function saveEdit() {
    const text = elements.textEditor.value;
    sendRequest('api/text', 'POST', { content: text })
        .then(data => {
            if (data.success) {
                isTextModified = false;
                elements.saveEditBtn.style.display = 'none';
                alert('修改已保存');
            } else {
                alert('保存失败: ' + data.message);
            }
        });
}

// 添加待办事项
function addTodoItem() {
    const content = elements.todoContent.value.trim();
    const date = elements.todoDate.value;
    
    if (!content) {
        alert('请输入待办内容');
        return;
    }
    
    if (!date) {
        alert('请选择截止日期');
        return;
    }
    
    sendRequest('api/todo', 'POST', { content: content, deadline: date })
        .then(data => {
            if (data.success) {
                // 清空输入框
                elements.todoContent.value = '';
                elements.todoDate.value = formatDateForInput(currentDate);
                
                // 重新加载待办事项
                loadTodoItems();
                alert('待办事项已添加');
            } else {
                alert('添加失败: ' + data.message);
            }
        });
}

// 修改选中的待办事项
function editSelectedTodo() {
    const selectedText = elements.todoList.value.substring(
        elements.todoList.selectionStart,
        elements.todoList.selectionEnd
    ).trim();
    
    if (!selectedText) {
        alert('请先选中一个待办事项');
        return;
    }
    
    // 提取待办事项索引
    const indexMatch = selectedText.match(/^(\d+)\./);
    if (indexMatch) {
        const index = parseInt(indexMatch[1]) - 1;
        
        // 这里可以实现更复杂的编辑待办事项对话框
        // 暂时使用prompt获取新内容和日期
        const newContent = prompt('请输入新的待办内容:', selectedText.split(' - ')[0].substring(3));
        if (newContent && newContent.trim()) {
            const newDate = prompt('请输入新的截止日期 (yyyy-MM-dd):', selectedText.split(' - ')[1] || formatDateForInput(currentDate));
            if (newDate && newDate.trim()) {
                // 调用后端API修改待办事项
                sendRequest('api/todo', 'PUT', { 
                    index: index, 
                    content: newContent.trim(), 
                    deadline: newDate.trim() 
                })
                .then(data => {
                    if (data.success) {
                        // 重新加载待办事项
                        loadTodoItems();
                        alert('待办事项已修改');
                    } else {
                        alert('修改失败: ' + data.message);
                    }
                });
            }
        }
    } else {
        alert('请完整选中一个待办事项');
    }
}

// 删除选中的待办事项
function deleteSelectedTodo() {
    const selectedText = elements.todoList.value.substring(
        elements.todoList.selectionStart,
        elements.todoList.selectionEnd
    ).trim();
    
    if (!selectedText) {
        alert('请先选中一个待办事项');
        return;
    }
    
    if (confirm('确定要删除选中的待办事项吗？')) {
        // 提取待办事项索引
        const indexMatch = selectedText.match(/^(\d+)\./);
        if (indexMatch) {
            const index = parseInt(indexMatch[1]) - 1;
            sendRequest('api/todo', 'DELETE', { index: index })
                .then(data => {
                    if (data.success) {
                        // 重新加载待办事项
                        loadTodoItems();
                        alert('待办事项已删除');
                    } else {
                        alert('删除失败: ' + data.message);
                    }
                });
        } else {
            alert('请完整选中一个待办事项');
        }
    }
}

// 更新待办事项剩余天数
function updateTodoDaysLeft() {
    // 这里应该从后端获取剩余天数
    // 暂时使用模拟数据
    elements.daysLeft.textContent = '距离最近截止日期剩余天数：3 天';
}

// 显示模态框
function showModal(title, body, footer) {
    elements.modalTitle.textContent = title;
    elements.modalBody.innerHTML = body;
    elements.modalFooter.innerHTML = footer;
    elements.modal.classList.add('show');
}

// 关闭模态框
function closeModal() {
    elements.modal.classList.remove('show');
}

// 发送请求到后端
function sendRequest(endpoint, method = 'GET', data = null) {
    const url = `http://localhost:8080/${endpoint}`;
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        }
    };
    
    if (data) {
        options.body = JSON.stringify(data);
    }
    
    return fetch(url, options)
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            // 使用try-catch处理JSON解析错误
            return response.text().then(text => {
                try {
                    return JSON.parse(text);
                } catch (error) {
                    console.error('JSON解析错误:', error, '响应文本:', text);
                    throw new Error('JSON解析错误: ' + error.message);
                }
            });
        })
        .catch(error => {
            console.error('请求错误:', error);
            alert('请求失败: ' + error.message);
            return { success: false, message: error.message };
        });
}

// 初始化应用
document.addEventListener('DOMContentLoaded', init);

// 键盘快捷键
document.addEventListener('keydown', (e) => {
    // Ctrl+S 保存
    if (e.ctrlKey && e.key === 's') {
        e.preventDefault();
        if (isTextModified) {
            saveEdit();
        }
    }
    
    // Ctrl+F 搜索
    if (e.ctrlKey && e.key === 'f') {
        e.preventDefault();
        toggleSearchPanel();
    }
});