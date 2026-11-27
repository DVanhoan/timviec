@extends('layouts.guest')
@section('title', 'Đăng nhập')
@section('content')
<form method="post" action="{{ url('/login') }}">
    @csrf
    <x-field name="email" label="Email" type="email" required autofocus autocomplete="email" />
    <x-field name="password" label="Mật khẩu" type="password" required autocomplete="current-password" />
    <label class="check"><input type="checkbox" name="remember" value="1"> Ghi nhớ đăng nhập</label>
    <p></p>
    <button class="btn block" type="submit">Đăng nhập</button>
</form>
<div class="links">
    <a href="{{ route('password.request') }}">Quên mật khẩu?</a>
    <a href="{{ route('register') }}">Đăng ký nhà tuyển dụng</a>
</div>
<p class="muted" style="margin-top:16px; font-size:.85rem; text-align:center">Ứng viên vui lòng dùng ứng dụng CareerUp trên Android.</p>
@endsection
