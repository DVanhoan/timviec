<!doctype html>
<html lang="vi">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="csrf-token" content="{{ csrf_token() }}">
    <title>@yield('title') · CareerUp</title>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.13.0/css/all.min.css">
    <link rel="stylesheet" href="{{ asset('css/app.css') }}">
</head>
<body>
@php($user = auth()->user())
@php($isAdmin = $user->role === 'admin')
<div class="app">
    <aside class="sidebar">
        <a class="brand" href="{{ url('/') }}">CAREER<span>UP</span></a>
        <div class="side-label"><i class="fas fa-cog"></i> {{ $isAdmin ? 'Bảng quản trị' : 'Quản lý tuyển dụng' }}</div>
        <nav class="nav">
            @if ($user->role === 'employer')
                <a href="{{ route('employer.dashboard') }}" @class(['active' => request()->routeIs('employer.dashboard')])><i class="fas fa-chart-line"></i> Tổng quan</a>
                <a href="{{ route('employer.jobs.index') }}" @class(['active' => request()->routeIs('employer.jobs.*', 'employer.applications.*')])><i class="fas fa-briefcase"></i> Tin tuyển dụng</a>
                <a href="{{ route('employer.conversations.index') }}" @class(['active' => request()->routeIs('employer.conversations.*')])>
                    <i class="fas fa-comments"></i> Tin nhắn @if ($unreadMessages)<span class="count">{{ $unreadMessages }}</span>@endif
                </a>
                <a href="{{ route('employer.posts.index') }}" @class(['active' => request()->routeIs('employer.posts.*')])><i class="fas fa-stream"></i> Cộng đồng</a>
                <a href="{{ route('employer.company.edit') }}" @class(['active' => request()->routeIs('employer.company.*')])><i class="fas fa-building"></i> Công ty</a>
            @else
                <a href="{{ route('admin.dashboard') }}" @class(['active' => request()->routeIs('admin.dashboard')])><i class="fas fa-chart-line"></i> Tổng quan</a>
                <a href="{{ route('admin.users.index') }}" @class(['active' => request()->routeIs('admin.users.*')])><i class="fas fa-users"></i> Tài khoản</a>
                <a href="{{ route('admin.jobs.index') }}" @class(['active' => request()->routeIs('admin.jobs.*')])><i class="fas fa-briefcase"></i> Tin tuyển dụng</a>
                <a href="{{ route('admin.posts.index') }}" @class(['active' => request()->routeIs('admin.posts.*')])><i class="fas fa-user-shield"></i> Kiểm duyệt</a>
            @endif
            <a href="{{ route('notifications.index') }}" @class(['active' => request()->routeIs('notifications.*')])>
                <i class="fas fa-bell"></i> Thông báo @if ($unreadNotifications)<span class="count">{{ $unreadNotifications }}</span>@endif
            </a>
        </nav>
    </aside>
    <div class="side-scrim" onclick="document.body.classList.remove('side-open')"></div>

    <div class="content">
        <nav class="topbar">
            <button type="button" class="btn ghost sm menu-btn" aria-label="Mở menu" onclick="document.body.classList.toggle('side-open')"><i class="fas fa-bars"></i></button>
            <div class="crumbs">{{ $isAdmin ? 'Bảng quản trị' : 'Quản lý tuyển dụng' }} <i class="fas fa-angle-right"></i> <b>@yield('title')</b></div>
            <div class="me">
                <span class="avatar" aria-hidden="true">{{ mb_strtoupper(mb_substr($user->name, 0, 1)) }}</span>
                <span class="me-name">{{ $user->name }}<small>{{ $isAdmin ? 'Quản trị viên' : 'Nhà tuyển dụng' }}</small></span>
                <form method="post" action="{{ route('logout') }}">
                    @csrf<button type="submit" class="btn ghost sm"><i class="fas fa-sign-out-alt"></i> Đăng xuất</button>
                </form>
            </div>
        </nav>
        <div class="shell">
            <main class="main">
                @if (session('status'))
                    <div class="alert ok" role="status">{{ session('status') }}</div>
                @endif
                @if ($errors->any())
                    <div class="alert err" role="alert"><ul>@foreach ($errors->all() as $error)<li>{{ $error }}</li>@endforeach</ul></div>
                @endif
                @yield('content')
            </main>
        </div>
        <footer class="footer">© {{ date('Y') }} CareerUp · Cổng nhà tuyển dụng &amp; quản trị</footer>
    </div>
</div>
@stack('scripts')
</body>
</html>
