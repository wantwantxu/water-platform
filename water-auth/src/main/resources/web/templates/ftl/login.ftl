<!doctype html>
<head>
    <title>智慧水文综合服务平台</title>
    <link rel="stylesheet" type="text/css" href="/static/css/login.css"/>
</head>

<body>

<div class="login-wrap">
    <div class="header-box">
        <h1>智慧水文综合服务平台</h1>
        <#--<div class="hb-right">
            <div class="hb-time">{{ time }}</div>
            <span class="hb-close" @click="logout"/>
        </div>-->
    </div>
    <div class="login-content">
        <div class="login-box">
            <div class="login-con">
                <h1>登录</h1>
                <div class="lm-tips">您好，欢迎登录</div>
                <form id="fm1" class="fm-v clearfix" action="/token/form" method="post" onsubmit="return checkForm()">
                    <input type="hidden" name="client_id" class="form-control" value="portal" placeholder="所属客户端">
                    <input type="hidden" name="grant_type" class="form-control" value="password" placeholder="所属客户端">
                    <div class="lm-form">
                        <div class="lm-form-item">
                            <input type="text" id="username" name="username" class="ipt" autocomplete="off">
                            <span>用户名</span>
                        </div>
                        <div class="lm-form-item">
                            <input type="password" id="password" name="password" class="ipt" autocomplete="off">
                            <span>密码</span>
                            <div class="lm-error" id="message"><#if error??>${error?html}</div></#if>
                            <div class="lm-error" id="error"></div>
                        </div>
                        <div class="lm-btn">
                            <button class="login-btn">登 录</button>
                        </div>
                    </div>
                </form>
                <div class="lm-footer">
                    <#--<div class="lm-kf">技术支持：开源社区</div>-->
                </div>
            </div>
        </div>
    </div>
</div>
</body>
<script type="text/javascript">
function checkForm() {
    const username = document.getElementById("username").value.replace(/\s/ig, '')
    const password = document.getElementById("password").value.replace(/\s/ig, '')
    let isRight = true
    if (username === '') {
        document.getElementById("error").innerHTML = '请输入用户名'
        isRight = false
    } else {
        document.getElementById("error").innerHTML = ''
    }
    if (password === '') {
        document.getElementById("error").innerHTML = '请输入密码'
        isRight = false
    } else {
        document.getElementById("error").innerHTML = ''
    }
    if (!isRight) {
        return false
    } else {
        return true
    }

}
</script>
</html>
