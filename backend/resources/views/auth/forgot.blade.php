@extends('layouts.guest')
@section('title', 'Quên mật khẩu')
@section('subtitle', 'Nhận mã đặt lại mật khẩu qua email')
@section('content')
<form method="post" action="{{ url('/forgot-password') }}">
    @csrf
    <x-field name="email" label="Email" type="email" required autofocus autocomplete="email" />
    <button class="btn block" type="submit">Gửi mã</button>
</form>
<div class="links">
    <a href="{{ route('login') }}">Quay lại đăng nhập</a>
    <a href="{{ route('password.reset') }}">Đã có mã?</a>
</div>
@endsection
