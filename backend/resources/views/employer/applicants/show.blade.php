@extends('layouts.app')
@section('title', $application->user->name)
@section('content')
@php($match = $application->analysis_snapshot ?? [])
@php($next = \App\Services\ApplicationService::nextStatuses($application->status))
<div class="page-head">
    <div>
        <h1>{{ $application->user->name }}</h1>
        <p>Ứng tuyển <a href="{{ route('employer.jobs.applicants', $application->job) }}">{{ $application->job->title }}</a> · {{ $application->created_at->vn()->format('d/m/Y H:i') }} · <x-status :status="$application->status" /></p>
    </div>
    <div class="row">
        @if ($application->resume)
            <a class="btn secondary" href="{{ route('employer.applications.resume', $application) }}">Tải CV ({{ $application->resume->filename }})</a>
        @endif
        <form class="inline" method="post" action="{{ route('employer.applications.message', $application) }}">@csrf<button class="btn ghost" type="submit">Nhắn tin</button></form>
    </div>
</div>
<div class="grid grid-3">
    <div class="span-2">
        <div class="card">
            <h2>Đánh giá AI</h2>
            <div class="row" style="margin-bottom:12px"><x-score :value="$match['score'] ?? null" /></div>
            <h3>Kỹ năng khớp</h3>
            <div class="chips" style="margin-bottom:12px">
                @forelse ($match['matched_skills'] ?? [] as $skill)<span class="chip match">{{ $skill }}</span>@empty<span class="muted">Không có</span>@endforelse
            </div>
            <h3>Kỹ năng còn thiếu</h3>
            <div class="chips" style="margin-bottom:12px">
                @forelse ($match['missing_skills'] ?? [] as $skill)<span class="chip miss">{{ $skill }}</span>@empty<span class="muted">Không có</span>@endforelse
            </div>
            @if (!empty($match['explanation']))<p class="muted" style="font-size:.85rem">{{ $match['explanation'] }}</p>@endif
        </div>
        @if ($application->interviewSession && $application->interviewSession->evaluation)
            @php($s = $application->interviewSession)
            @php($criteria = ['relevance' => 'Liên quan', 'expertise' => 'Chuyên môn', 'structure' => 'Cấu trúc', 'clarity' => 'Rõ ràng', 'evidence' => 'Ví dụ và bằng chứng'])
            <div class="card">
                <h2>Kết quả luyện phỏng vấn với AI</h2>
                <p class="muted">Ứng viên tự đính kèm · {{ $s->role }} · {{ $s->level }} · {{ $s->finished_at?->vn()->format('d/m/Y') }}</p>
                <div class="row" style="margin-bottom:10px"><x-score :value="$s->overall_score" /> <span class="badge">{{ \App\Models\InterviewSession::label($s->overall_score) }}</span></div>
                @if (!empty($s->evaluation['summary']))<p class="pre">{{ $s->evaluation['summary'] }}</p>@endif
                <table>
                    <tbody>
                    @foreach ($s->evaluation['criteria'] ?? [] as $c)
                        <tr><td>{{ $criteria[$c['code']] ?? $c['code'] }}</td><td class="num" style="text-align:right"><b>{{ $c['score'] }}/10</b></td></tr>
                    @endforeach
                    </tbody>
                </table>
                <p class="muted" style="font-size:.85rem; margin-top:10px">Điểm do AI chấm trên buổi luyện tập, chỉ để tham khảo, không thay cho phỏng vấn thật.</p>
            </div>
        @endif
        @if ($application->cover_letter)
            <div class="card"><h2>Thư giới thiệu</h2><p class="pre">{{ $application->cover_letter }}</p></div>
        @endif
        <div class="card">
            <h2>Hồ sơ</h2>
            @if ($application->user->summary)<p class="pre">{{ $application->user->summary }}</p>@endif
            @if ($application->user->skills)
                <div class="chips" style="margin-bottom:12px">@foreach ($application->user->skills as $skill)<span class="chip">{{ $skill }}</span>@endforeach</div>
            @endif
            @foreach (['experience' => 'Kinh nghiệm', 'education' => 'Học vấn', 'award' => 'Giải thưởng', 'language' => 'Ngoại ngữ'] as $kind => $heading)
                @php($items = $entries->where('kind', $kind))
                @if ($items->isNotEmpty())
                    <h3 style="margin-top:14px">{{ $heading }}</h3>
                    @foreach ($items as $entry)
                        @php($d = $entry->data)
                        <p>
                            <b>{{ $d['title'] ?? $d['level'] ?? $d['name'] ?? '' }}</b>
                            {{ isset($d['company']) ? '· ' . $d['company'] : '' }}{{ isset($d['institution']) ? '· ' . $d['institution'] : '' }}{{ isset($d['achievement']) ? '· ' . $d['achievement'] : '' }}
                            @if (isset($d['start_date']))<br><small>{{ $d['start_date'] }} – {{ !empty($d['current']) ? 'nay' : ($d['end_date'] ?? '') }}</small>@endif
                            @if ($kind === 'language')<br><small>Nói {{ $d['oral'] ?? '?' }}/10 · Viết {{ $d['written'] ?? '?' }}/10</small>@endif
                        </p>
                    @endforeach
                @endif
            @endforeach
        </div>
    </div>
    <div>
        <div class="card">
            <h2>Cập nhật trạng thái</h2>
            @if (empty($next))
                <p class="muted">Đơn đã ở trạng thái cuối.</p>
            @else
                <div class="stack">
                    @foreach (array_diff($next, ['interview']) as $status)
                        <form method="post" action="{{ route('employer.applications.review', $application) }}">
                            @csrf @method('patch')
                            <input type="hidden" name="status" value="{{ $status }}">
                            <button class="btn block {{ $status === 'rejected' ? 'danger' : ($status === 'reviewing' ? 'secondary' : '') }}" type="submit">{{ \App\Services\ApplicationService::label($status) }}</button>
                        </form>
                    @endforeach
                </div>
                <p class="muted" style="font-size:.85rem; margin-top:10px">Ứng viên nhận thông báo khi trạng thái thay đổi.</p>
            @endif
        </div>
        <div class="card">
            <h2>Lịch phỏng vấn</h2>
            @if ($application->status === 'interview')
                @php($responses = ['pending' => 'gray', 'accepted' => 'green', 'declined' => 'red'])
                <p><b>{{ $application->interview_at?->vn()->format('H:i, d/m/Y') }}</b></p>
                <p>{{ \App\Services\ApplicationService::INTERVIEW_MODES[$application->interview_mode] ?? '' }}: {{ $application->interview_location }}</p>
                @if ($application->interview_note)<p class="pre muted">{{ $application->interview_note }}</p>@endif
                <p>Ứng viên: <span class="badge {{ $responses[$application->interview_response] ?? 'gray' }}">{{ \App\Services\ApplicationService::INTERVIEW_RESPONSES[$application->interview_response] ?? 'Chờ xác nhận' }}</span></p>
            @endif
            @if ($application->status === 'interview' || in_array('interview', $next, true))
                <form method="post" action="{{ route('employer.applications.interview', $application) }}" style="margin-top:10px">
                    @csrf
                    <div class="field">
                        <label for="interview_at">Thời gian</label>
                        <input id="interview_at" type="datetime-local" name="interview_at" required value="{{ old('interview_at', $application->interview_at?->vn()->format('Y-m-d\TH:i')) }}">
                    </div>
                    <div class="field">
                        <label for="interview_mode">Hình thức</label>
                        <select id="interview_mode" name="interview_mode">
                            @foreach (\App\Services\ApplicationService::INTERVIEW_MODES as $key => $label)
                                <option value="{{ $key }}" @selected(old('interview_mode', $application->interview_mode) === $key)>{{ $label }}</option>
                            @endforeach
                        </select>
                    </div>
                    <div class="field">
                        <label for="interview_location">Địa điểm hoặc đường dẫn họp</label>
                        <input id="interview_location" type="text" name="interview_location" required maxlength="300" value="{{ old('interview_location', $application->interview_location) }}" placeholder="Ví dụ: https://meet.google.com/... hoặc 12 Lê Duẩn, Đà Nẵng">
                    </div>
                    <div class="field">
                        <label for="interview_note">Ghi chú cho ứng viên</label>
                        <textarea id="interview_note" name="interview_note" maxlength="2000">{{ old('interview_note', $application->interview_note) }}</textarea>
                    </div>
                    <button class="btn block" type="submit">{{ $application->status === 'interview' ? 'Đổi lịch' : 'Gửi lời mời phỏng vấn' }}</button>
                </form>
            @elseif ($application->status !== 'interview')
                <p class="muted">Chuyển đơn sang “Đang xem xét” hoặc “Vào danh sách ngắn” để mời phỏng vấn.</p>
            @endif
        </div>
        <div class="card">
            <h2>Liên hệ</h2>
            <p>{{ $application->user->email }}</p>
            @if ($application->user->phone)<p>{{ $application->user->phone }}</p>@endif
            @if ($application->user->location)<p>{{ $application->user->location }}</p>@endif
        </div>
    </div>
</div>
@endsection
