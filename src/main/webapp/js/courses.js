(function () {
    'use strict';

    var tableBody = document.getElementById('courseBody');
    var summary = document.getElementById('courseSummary');
    var emptyState = document.getElementById('emptyState');
    var notice = document.getElementById('notice');
    var refreshButton = document.getElementById('refreshButton');
    var logoutButton = document.getElementById('logoutButton');
    var redirectTimer = null;

    function showNotice(text, kind) {
        notice.textContent = text;
        notice.className = 'notice ' + (kind === 'warn' ? 'is-warn' : 'is-error');
        notice.hidden = false;
    }

    function hideNotice() {
        notice.hidden = true;
    }

    function setLoading(loading) {
        // 兼容性保护：若页面结构变动导致按钮不存在，不影响课程刷新逻辑
        refreshButton.disabled = loading || (logoutButton !== null && logoutButton.disabled);
        if (loading) {
            summary.textContent = '正在加载课程数据…';
        }
    }

    function renderSkeleton() {
        tableBody.textContent = '';
        var row = document.createElement('tr');
        row.className = 'skeleton-row';
        var cell = document.createElement('td');
        cell.colSpan = 6;
        for (var i = 0; i < 3; i++) {
            var bar = document.createElement('span');
            bar.className = 'skeleton';
            cell.appendChild(bar);
        }
        row.appendChild(cell);
        tableBody.appendChild(row);
    }

    function createCell(text, className) {
        var cell = document.createElement('td');
        if (className) {
            cell.className = className;
        }
        cell.textContent = text; // 统一使用 textContent，避免把数据当 HTML 解析
        return cell;
    }

    function renderRow(course) {
        var row = document.createElement('tr');

        row.appendChild(createCell(course.courseId, 'course-id'));
        row.appendChild(createCell(course.courseName, 'course-name'));
        row.appendChild(createCell(course.teacherName));
        row.appendChild(createCell(String(course.credits), 'col-num'));
        row.appendChild(createCell(String(course.capacity), 'col-num'));

        var remainingCell = document.createElement('td');
        remainingCell.className = 'col-num';
        var badge = document.createElement('span');
        badge.className = 'badge' + (course.remaining <= 5 ? ' is-low' : '');
        badge.textContent = String(course.remaining);
        remainingCell.appendChild(badge);
        row.appendChild(remainingCell);

        return row;
    }

    function renderCourses(courses) {
        tableBody.textContent = '';

        if (!courses || courses.length === 0) {
            emptyState.hidden = false;
            summary.textContent = '暂无可选课程';
            return;
        }

        emptyState.hidden = true;
        var fragment = document.createDocumentFragment();
        for (var i = 0; i < courses.length; i++) {
            fragment.appendChild(renderRow(courses[i]));
        }
        tableBody.appendChild(fragment);
        summary.textContent = '共 ' + courses.length + ' 门课程可选';
    }

    function redirectToLogin(message) {
        showNotice(message, 'warn');
        summary.textContent = '会话已失效';
        tableBody.textContent = '';
        emptyState.hidden = true;
        if (redirectTimer === null) {
            redirectTimer = window.setTimeout(function () {
                window.location.replace('./index.html');
            }, 1500);
        }
    }

    async function loadCourses() {
        if (redirectTimer !== null) {
            return;
        }
        setLoading(true);
        hideNotice();
        emptyState.hidden = true;
        renderSkeleton();

        try {
            var response = await fetch('./api/courses', {credentials: 'same-origin'});

            if (response.status === 401) {
                redirectToLogin('登录状态已失效，请重新登录，正在返回登录页面…');
                return;
            }

            var result = null;
            try {
                result = await response.json();
            } catch (parseError) {
                result = null;
            }

            if (!response.ok || !result || result.code !== 'SUCCESS') {
                tableBody.textContent = '';
                summary.textContent = '课程加载失败';
                if (response.status === 500 || (result && result.code === 'INTERNAL_ERROR')) {
                    showNotice('服务器内部错误，课程加载失败，请稍后点击“刷新列表”重试。', 'error');
                } else {
                    showNotice('课程加载失败（HTTP ' + response.status + '），请稍后重试。', 'error');
                }
                return;
            }

            renderCourses(result.data);
        } catch (networkError) {
            tableBody.textContent = '';
            summary.textContent = '课程加载失败';
            showNotice('网络异常，无法获取课程数据，请检查网络后点击“刷新列表”重试。', 'error');
        } finally {
            setLoading(false);
        }
    }

    refreshButton.addEventListener('click', loadCourses);

    // 退出登录：先让服务端销毁会话，再返回登录页；即使请求失败也照常返回
    async function logout() {
        if (logoutButton === null || logoutButton.disabled) {
            return;
        }
        if (redirectTimer !== null) {
            window.clearTimeout(redirectTimer);
            redirectTimer = null;
        }
        logoutButton.disabled = true;
        refreshButton.disabled = true;
        logoutButton.textContent = '正在退出…';
        try {
            await fetch('./api/logout', {method: 'POST', credentials: 'same-origin'});
        } catch (networkError) {
            // 网络异常不影响本地返回登录页，服务端会话仍会按超时策略失效
        }
        window.location.replace('./index.html');
    }

    if (logoutButton !== null) {
        logoutButton.addEventListener('click', logout);
    }

    // 从浏览器往返缓存恢复页面时不使用旧数据，重新向服务器确认会话
    window.addEventListener('pageshow', function (event) {
        if (event.persisted) {
            loadCourses();
        }
    });

    loadCourses();
})();
