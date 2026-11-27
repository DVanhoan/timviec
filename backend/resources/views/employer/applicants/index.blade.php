@extends('layouts.app')
@section('title', 'Ứng viên · ' . $job->title)
@section('content')
<div class="page-head">
    <div>
        <h1>{{ $job->title }}</h1>
        <p>{{ $job->location }} · {{ $applications->count() }} ứng viên · @if ($job->isOpen())<span class="badge green">Đang mở</span>@elseif ($job->isExpired())<span class="badge orange">Hết hạn {{ $job->deadline->format('d/m/Y') }}</span>@else<span class="badge gray">Đã đóng</span>@endif</p>
    </div>
    <div class="row">
        @if ($job->isOpen())<a class="btn" href="{{ route('employer.jobs.candidates', $job) }}">Tìm ứng viên phù hợp</a>@endif
        <a class="btn ghost" href="{{ route('employer.jobs.edit', $job) }}">Sửa tin</a>
        <a class="btn ghost" href="{{ route('employer.jobs.index') }}">← Danh sách tin</a>
    </div>
</div>
<form class="filters" method="get">
    <div class="field">
        <label for="status">Trạng thái</label>
        <select id="status" name="status">
            <option value="">Tất cả</option>
            @foreach (\App\Services\ApplicationService::LABELS as $key => $label)
                <option value="{{ $key }}" @selected(request('status') === $key)>{{ $label }}</option>
            @endforeach
        </select>
    </div>
    <div class="field">
        <label for="sort">Sắp xếp</label>
        <select id="sort" name="sort">
            <option value="score" @selected(request('sort', 'score') === 'score')>Điểm AI cao nhất</option>
            <option value="newest" @selected(request('sort') === 'newest')>Mới nhất</option>
        </select>
    </div>
    <button class="btn ghost" type="submit">Lọc</button>
</form>
<div class="card">
    @if ($applications->isEmpty())
        <div class="empty">Chưa có ứng viên phù hợp bộ lọc.</div>
    @else
        <div class="table-wrap"><table>
            <thead><tr><th>Ứng viên</th><th>Điểm AI</th><th>Kỹ năng khớp / thiếu</th><th>Trạng thái</th><th>Ngày nộp</th><th></th></tr></thead>
            <tbody>
            @foreach ($applications as $a)
                @php($match = $a->analysis_snapshot ?? [])
                <tr>
                    <td><a href="{{ route('employer.applications.show', $a) }}"><b>{{ $a->user->name }}</b></a><br><small>{{ $a->user->location ?: $a->user->email }}</small></td>
                    <td><x-score :value="$match['score'] ?? null" /></td>
                    <td>
                        <div class="chips">
                            @foreach ($match['matched_skills'] ?? [] as $skill)<span class="chip match">{{ $skill }}</span>@endforeach
                            @foreach ($match['missing_skills'] ?? [] as $skill)<span class="chip miss">{{ $skill }}</span>@endforeach
                        </div>
                    </td>
                    <td>
                        <x-status :status="$a->status" />
                        @if ($a->status === 'interview')
                            <br><small>{{ $a->interview_at?->vn()->format('H:i d/m') }} · {{ \App\Services\ApplicationService::INTERVIEW_RESPONSES[$a->interview_response] ?? '' }}</small>
                        @endif
                    </td>
                    <td class="num">{{ $a->created_at->vn()->format('d/m/Y') }}</td>
                    <td><a class="btn secondary sm" href="{{ route('employer.applications.show', $a) }}">Xem</a></td>
                </tr>
            @endforeach
            </tbody>
        </table></div>
        <p class="muted" style="margin:12px 0 0; font-size:.85rem">Điểm AI kết hợp kỹ năng chuyên môn, kỹ năng mềm, kinh nghiệm và độ hợp ngữ nghĩa giữa CV với mô tả công việc. Là gợi ý xếp hạng, không phải xác suất trúng tuyển.</p>
    @endif
</div>
@endsection
