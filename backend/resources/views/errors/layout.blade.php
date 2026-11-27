<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>@yield('code') · CareerUp</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap">
    <link rel="stylesheet" href="{{ asset('css/app.css') }}">
</head>
<body>
<div class="auth">
    <div class="card" style="text-align:center">
        <div class="brand">CAREER<span>UP</span></div>
        <div style="font-size:3rem; font-weight:700; color:var(--primary); line-height:1.2">@yield('code')</div>
        <h1 style="margin:8px 0">@yield('title')</h1>
        <p class="muted">@yield('message')</p>
        <a class="btn" href="{{ url('/') }}">Về trang chủ</a>
    </div>
</div>
</body>
</html>
