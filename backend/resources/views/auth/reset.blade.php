@extends('layouts.guest')
@section('title', 'Đặt lại mật khẩu')
@section('subtitle', 'Nhập mã 8 số trong email (hiệu lực 15 phút)')
@section('content')
<form method="post" action="{{ url('/reset-password') }}">
    @csrf
    <x-field name="email" label="Email" type="email" :value="$email" required autocomplete="email" />
    <x-field name="code" label="Mã xác nhận" required inputmode="numeric" maxlength="8" autocomplete="one-time-code" />
    <x-field name="password" label="Mật khẩu mới" type="password" required autocomplete="new-password" />
    <x-field name="password_confirmation" label="Nhập lại mật khẩu mới" type="password" required autocomplete="new-password" />
    <button class="btn block" type="submit">Đặt lại mật khẩu</button>
</form>
<div class="links"><a href="{{ route('login') }}">Quay lại đăng nhập</a></div>
@endsection
