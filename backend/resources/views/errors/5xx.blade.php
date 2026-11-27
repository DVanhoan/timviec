@extends('errors.layout')
@section('code', $exception->getStatusCode())
@section('title', 'Lỗi máy chủ')
@section('message', 'Đã có lỗi xảy ra. Vui lòng thử lại sau.')
