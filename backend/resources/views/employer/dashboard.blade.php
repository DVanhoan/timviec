@extends('layouts.app')
@section('title', 'Tổng quan')
@section('content')
<div class="page-head">
    <div>
        <h1>{{ $company->name }}</h1>
        <p>Tổng quan hoạt động tuyển dụng</p>
    </div>
    <a class="btn" href="{{ route('employer.jobs.create') }}">+ Đăng tin mới</a>
</div>
<div class="grid grid-4" style="margin-bottom:20px">
    <div class="stat"><i class="fas fa-briefcase"></i><div class="value">{{ $openJobs }}</div><div class="label">Tin đang mở</div></div>
    <div class="stat"><i class="fas fa-bell"></i><div class="value">{{ $newApplications }}</div><div class="label">Đơn mới chưa xem</div></div>
    <div class="stat"><i class="fas fa-file-alt"></i><div class="value">{{ $totalApplications }}</div><div class="label">Tổng số đơn</div></div>
    <div class="stat"><i class="fas fa-comments"></i><div class="value">{{ $unreadMessages }}</div><div class="label">Tin nhắn chưa đọc</div></div>
</div>
<div class="card">
    <h2>Đơn ứng tuyển gần đây</h2>
    @if ($recent->isEmpty())
        <div class="empty">Chưa có đơn nào. Đăng tin để bắt đầu nhận ứng viên.</div>
    @else
        <div class="table-wrap"><table>
            <thead><tr><th>Ứng viên</th><th>Vị trí</th><th>Điểm AI</th><th>Trạng thái</th><th>Ngày nộp</th></tr></thead>
            <tbody>
            @foreach ($recent as $a)
                <tr>
                    <td><a href="{{ route('employer.applications.show', $a) }}">{{ $a->user->name }}</a></td>
                    <td>{{ $a->job->title }}</td>
                    <td><x-score :value="$a->analysis_snapshot['score'] ?? null" /></td>
                    <td><x-status :status="$a->status" /></td>
                    <td class="num">{{ $a->created_at->vn()->format('d/m/Y') }}</td>
                </tr>
            @endforeach
            </tbody>
        </table></div>
    @endif
</div>
@endsection
