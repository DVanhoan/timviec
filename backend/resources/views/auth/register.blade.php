@extends('layouts.guest')
@section('title', 'Đăng ký nhà tuyển dụng')
@section('subtitle', 'Tạo tài khoản nhà tuyển dụng')
@section('content')
<form method="post" action="{{ url('/register') }}">
    @csrf
    <x-field name="name" label="Họ tên người liên hệ" required autocomplete="name" />
    <x-field name="company_name" label="Tên công ty" required autocomplete="organization" />
    <x-field name="email" label="Email công việc" type="email" required autocomplete="email" />
    <x-field name="password" label="Mật khẩu" type="password" required autocomplete="new-password" hint="Tối thiểu 8 ký tự." />
    <x-field name="password_confirmation" label="Nhập lại mật khẩu" type="password" required autocomplete="new-password" />
    <button class="btn block" type="submit">Tạo tài khoản</button>
</form>
<div class="links"><a href="{{ route('login') }}">Đã có tài khoản? Đăng nhập</a></div>
@endsection
