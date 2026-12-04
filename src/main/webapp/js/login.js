(function () {
    'use strict';

    var form = document.getElementById('loginForm');
    var studentIdInput = document.getElementById('studentId');
    var passwordInput = document.getElementById('password');
    var messageBox = document.getElementById('formMessage');
    var loginButton = document.getElementById('loginButton');

    function showMessage(text, isInfo) {
        messageBox.textContent = text;
        messageBox.classList.toggle('is-info', Boolean(isInfo));
        messageBox.hidden = false;
    }

    function clearMessage() {
        messageBox.textContent = '';
        messageBox.hidden = true;
    }

    function setLoading(loading) {
        loginButton.disabled = loading;
        loginButton.classList.toggle('is-loading', loading);
        loginButton.querySelector('.btn-label').textContent = loading ? '登录中' : '登录';
    }

    /** 根据 HTTP 状态码与 code 判断结果，不只依赖 message 文本。 */
    function describeFailure(response, result) {
        if (result && result.code === 'INVALID_PARAMETER') {
            return '学号和密码不能为空，请重新输入。';
        }
        if (result && result.code === 'INVALID_CREDENTIALS') {
            return '学号或密码错误，请重新输入。';
        }
        if (result && result.code === 'INTERNAL_ERROR') {
            return '服务器内部错误，请稍后重试。';
        }
        if (response.status === 401) {
            return '学号或密码错误，请重新输入。';
        }
        if (response.status === 400) {
            return '请求参数无效，请检查后重试。';
        }
        return '登录失败（HTTP ' + response.status + '），请稍后重试。';
    }

    form.addEventListener('submit', async function (event) {
        event.preventDefault();
        clearMessage();

        // 原始值不做裁剪，交由服务端按原始字符串校验；这里只拦截明显的空提交
        var studentId = studentIdInput.value;
        var password = passwordInput.value;

        if (studentId.trim() === '' || password.trim() === '') {
            showMessage('请输入学号和密码。');
            (studentId.trim() === '' ? studentIdInput : passwordInput).focus();
            return;
        }

        setLoading(true);
        try {
            var response = await fetch('./api/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
                body: new URLSearchParams({studentId: studentId, password: password}),
                credentials: 'same-origin'
            });

            var result = null;
            try {
                result = await response.json();
            } catch (parseError) {
                result = null;
            }

            if (response.ok && result && result.code === 'SUCCESS') {
                passwordInput.value = '';
                showMessage('登录成功，正在跳转…', true);
                window.location.replace('./courses.html');
                return;
            }

            showMessage(describeFailure(response, result));
            passwordInput.value = '';
            passwordInput.focus();
        } catch (networkError) {
            showMessage('网络异常，无法连接服务器，请检查网络后重试。');
        } finally {
            setLoading(false);
        }
    });
})();
