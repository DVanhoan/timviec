@extends('layouts.app')
@section('title', 'Quản trị')
@section('content')
<div class="page-head"><div><h1>Tổng quan hệ thống</h1></div></div>
<div class="grid grid-4" style="margin-bottom:20px">
    <div class="stat"><i class="fas fa-users"></i><div class="value">{{ $users['candidate'] ?? 0 }}</div><div class="label">Ứng viên</div></div>
    <div class="stat"><i class="fas fa-user-tie"></i><div class="value">{{ $users['employer'] ?? 0 }}</div><div class="label">Nhà tuyển dụng</div></div>
    <div class="stat"><i class="fas fa-building"></i><div class="value">{{ $openJobs }}</div><div class="label">Tin đang mở ({{ $closedJobs }} đã đóng)</div></div>
    <div class="stat"><i class="fas fa-user-lock"></i><div class="value">{{ $locked }}</div><div class="label">Tài khoản bị khoá</div></div>
</div>
<div class="grid grid-2">
    <div class="card">
        <h2>Đơn ứng tuyển theo trạng thái</h2>
        <table>
            <tbody>
            @foreach (\App\Services\ApplicationService::LABELS as $key => $label)
                <tr><td><x-status :status="$key" /></td><td class="num" style="text-align:right">{{ $applications[$key] ?? 0 }}</td></tr>
            @endforeach
            </tbody>
        </table>
        <p class="muted" style="margin-top:10px">{{ $posts }} bài viết cộng đồng</p>
    </div>
    <div class="card">
        <h2>Tài khoản mới</h2>
        @php($roles = ['candidate' => 'Ứng viên', 'employer' => 'Nhà tuyển dụng', 'admin' => 'Quản trị'])
        <div class="table-wrap"><table>
            <tbody>
            @foreach ($newUsers as $u)
                <tr><td>{{ $u->name }}<br><small>{{ $u->email }}</small></td><td style="text-align:right"><span class="badge gray">{{ $roles[$u->role] ?? $u->role }}</span></td></tr>
            @endforeach
            </tbody>
        </table></div>
        <p style="margin-top:10px"><a href="{{ route('admin.users.index') }}">Xem tất cả tài khoản →</a></p>
    </div>
</div>
@endsection
