@extends('layouts.app')
@section('title', 'Tìm ứng viên · ' . $job->title)
@section('content')
<div class="page-head">
    <div>
        <h1>Tìm ứng viên cho “{{ $job->title }}”</h1>
        <p>Ứng viên đã cho phép nhà tuyển dụng tìm thấy, xếp theo điểm khớp AI với tin này</p>
    </div>
    <div class="row">
        <a class="btn ghost" href="{{ route('employer.jobs.applicants', $job) }}">Ứng viên đã nộp đơn</a>
    </div>
</div>
@if (!$job->isOpen())
    <div class="alert err">Tin đang đóng hoặc đã hết hạn nộp hồ sơ. Mở lại tin (hoặc gia hạn) để tìm và mời ứng viên.</div>
@else
<form class="filters" method="get">
    <div class="field"><label for="location">Nơi ở</label><input id="location" type="search" name="location" value="{{ request('location') }}" placeholder="Ví dụ: da nang"></div>
    <div class="field">
        <label for="min_score">Điểm khớp tối thiểu</label>
        <select id="min_score" name="min_score">
            <option value="">Tất cả</option>
            @foreach ([50, 60, 70, 80] as $s)<option value="{{ $s }}" @selected((string) request('min_score') === (string) $s)>Từ {{ $s }}</option>@endforeach
        </select>
    </div>
    <button class="btn ghost" type="submit">Lọc</button>
</form>
<div class="card">
    @if ($rows->isEmpty())
        <div class="empty">Chưa có ứng viên phù hợp bộ lọc.</div>
    @else
        <div class="table-wrap"><table>
            <thead><tr><th>Ứng viên</th><th>Điểm AI</th><th>Kỹ năng khớp / thiếu</th><th>Kinh nghiệm</th><th></th></tr></thead>
            <tbody>
            @foreach ($rows as $row)
                @php($u = $row['user'])
                @php($match = $row['match'])
                <tr>
                    <td><a href="{{ route('employer.jobs.candidates.show', [$job, $u]) }}"><b>{{ $u->name }}</b></a><br><small>{{ $u->location ?: '—' }}</small></td>
                    <td><x-score :value="$match['score'] ?? null" /></td>
                    <td>
                        <div class="chips">
                            @foreach ($match['matched_skills'] ?? [] as $skill)<span class="chip match">{{ $skill }}</span>@endforeach
                            @foreach (array_slice($match['missing_skills'] ?? [], 0, 4) as $skill)<span class="chip miss">{{ $skill }}</span>@endforeach
                        </div>
                    </td>
                    <td class="num">{{ isset($row['resume']->analysis['experience_years']) ? $row['resume']->analysis['experience_years'] . ' năm' : '—' }}</td>
                    <td>
                        @if ($row['application_id'])
                            <a class="badge green" href="{{ route('employer.applications.show', $row['application_id']) }}">Đã ứng tuyển</a>
                        @elseif ($row['invited_at'])
                            <span class="badge gray">Đã mời {{ \Illuminate\Support\Carbon::parse($row['invited_at'])->vn()->format('d/m') }}</span>
                        @else
                            <a class="btn sm" href="{{ route('employer.jobs.candidates.show', [$job, $u]) }}">Xem và mời</a>
                        @endif
                    </td>
                </tr>
            @endforeach
            </tbody>
        </table></div>
        <p class="muted" style="margin:12px 0 0; font-size:.85rem">Điểm AI kết hợp kỹ năng chuyên môn, kỹ năng mềm, kinh nghiệm và độ hợp ngữ nghĩa giữa CV với mô tả công việc. Là gợi ý xếp hạng, không phải quyết định tuyển dụng.</p>
    @endif
</div>
@endif
@endsection
