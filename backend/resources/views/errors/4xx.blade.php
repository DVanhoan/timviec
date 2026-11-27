@extends('errors.layout')
@section('code', $exception->getStatusCode())
@section('title', 'Có lỗi xảy ra')
@section('message', 'Yêu cầu không thể xử lý. Vui lòng thử lại.')
