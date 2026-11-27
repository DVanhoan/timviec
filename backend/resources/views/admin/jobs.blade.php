@extends('layouts.app')
@section('title', 'Tin tuyển dụng')
@section('content')
<div class="page-head"><div><h1>Tin tuyển dụng</h1><p>Đóng tin vi phạm hoặc hết hạn</p></div></div>
<form class="filters" method="get">
    <div class="field"><label for="q">Tìm theo tiêu đề</label><input id="q" type="search" name="q" value="{{ request('q') }}"></div>
    <div class="field">
        <label for="status">Trạng thái</label>
        <select id="status" name="status"><option value="">Tất cả</option><option value="open" @selected(request('status') === 'open')>Đang mở</option><option value="closed" @selected(request('status') === 'closed')>Đã đóng</option></select>
    </div>
    <button class="btn ghost" type="submit">Lọc</button>
</form>
<div class="card">
    <div class="table-wrap"><table>
        <thead><tr><th>Vị trí</th><th>Công ty</th><th>Đơn</th><th>Trạng thái</th><th>Ngày đăng</th><th></th></tr></thead>
        <tbody>
        @forelse ($jobs as $job)
            <tr>
                <td><b>{{ $job->title }}</b><br><small>{{ $job->location }}</small></td>
                <td>{{ $job->company?->name }}</td>
                <td class="num">{{ $job->applications_count }}</td>
                <td>@if ($job->is_active)<span class="badge green">Đang mở</span>@else<span class="badge gray">Đã đóng</span>@endif</td>
                <td class="num">{{ $job->created_at->vn()->format('d/m/Y') }}</td>
                <td>
                    <form method="post" action="{{ route('admin.jobs.toggle', $job) }}">
                        @csrf<button class="btn {{ $job->is_active ? 'danger' : 'secondary' }} sm" type="submit">{{ $job->is_active ? 'Đóng' : 'Mở lại' }}</button>
                    </form>
                </td>
            </tr>
        @empty
            <tr><td colspan="6" class="empty">Không có tin phù hợp.</td></tr>
        @endforelse
        </tbody>
    </table></div>
    {{ $jobs->links() }}
</div>
@endsection
