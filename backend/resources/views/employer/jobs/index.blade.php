@extends('layouts.app')
@section('title', 'Tin tuyển dụng')
@section('content')
<div class="page-head">
    <div><h1>Tin tuyển dụng</h1><p>Quản lý tin và xem ứng viên</p></div>
    <a class="btn" href="{{ route('employer.jobs.create') }}">+ Đăng tin mới</a>
</div>
<form class="filters" method="get">
    <div class="field">
        <label for="status">Trạng thái</label>
        <select id="status" name="status" onchange="this.form.submit()">
            <option value="">Tất cả</option>
            <option value="open" @selected(request('status') === 'open')>Đang mở</option>
            <option value="closed" @selected(request('status') === 'closed')>Đã đóng</option>
        </select>
    </div>
    <noscript><button class="btn ghost" type="submit">Lọc</button></noscript>
</form>
<div class="card">
    @if ($jobs->isEmpty())
        <div class="empty">Chưa có tin nào. <a href="{{ route('employer.jobs.create') }}">Đăng tin đầu tiên</a>.</div>
    @else
        <div class="table-wrap"><table>
            <thead><tr><th>Vị trí</th><th>Địa điểm</th><th>Ứng viên</th><th>Trạng thái</th><th>Ngày đăng</th><th>Hạn nộp</th><th></th></tr></thead>
            <tbody>
            @foreach ($jobs as $job)
                <tr>
                    <td><a href="{{ route('employer.jobs.applicants', $job) }}"><b>{{ $job->title }}</b></a><br><small>{{ $job->level }} · {{ \App\Http\Requests\JobRequest::EMPLOYMENT_TYPES[$job->employment_type] ?? $job->employment_type }}</small></td>
                    <td>{{ $job->location }}</td>
                    <td class="num">{{ $job->applications_count }} @if ($job->new_applications_count)<span class="badge orange">{{ $job->new_applications_count }} mới</span>@endif</td>
                    <td>@if ($job->isOpen())<span class="badge green">Đang mở</span>@elseif ($job->isExpired())<span class="badge orange">Hết hạn</span>@else<span class="badge gray">Đã đóng</span>@endif</td>
                    <td class="num">{{ $job->created_at->vn()->format('d/m/Y') }}</td>
                    <td class="num">{{ $job->deadline?->format('d/m/Y') ?? '—' }}</td>
                    <td class="row" style="justify-content:flex-end">
                        @if ($job->isOpen())<a class="btn sm" href="{{ route('employer.jobs.candidates', $job) }}">Tìm ứng viên</a>@endif
                        <a class="btn ghost sm" href="{{ route('employer.jobs.edit', $job) }}">Sửa</a>
                        <form class="inline" method="post" action="{{ route('employer.jobs.toggle', $job) }}">
                            @csrf<button class="btn {{ $job->is_active ? 'danger' : 'secondary' }} sm" type="submit">{{ $job->is_active ? 'Đóng' : 'Mở lại' }}</button>
                        </form>
                    </td>
                </tr>
            @endforeach
            </tbody>
        </table></div>
        {{ $jobs->links() }}
    @endif
</div>
@endsection
