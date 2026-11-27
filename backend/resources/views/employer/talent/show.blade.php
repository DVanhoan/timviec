@extends('layouts.app')
@section('title', $row['user']->name)
@section('content')
@php($u = $row['user'])
@php($match = $row['match'])
<div class="page-head">
    <div>
        <h1>{{ $u->name }}</h1>
        <p>{{ $u->location ?: 'Chưa cập nhật nơi ở' }} · Đối sánh với “{{ $job->title }}”</p>
    </div>
    <a class="btn ghost" href="{{ route('employer.jobs.candidates', $job) }}">← Danh sách</a>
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
            <div class="chips">
                @forelse ($match['missing_skills'] ?? [] as $skill)<span class="chip miss">{{ $skill }}</span>@empty<span class="muted">Không có</span>@endforelse
            </div>
        </div>
        <div class="card">
            <h2>Hồ sơ</h2>
            @if ($u->summary)<p class="pre">{{ $u->summary }}</p>@endif
            <h3>Kỹ năng từ CV</h3>
            <div class="chips" style="margin-bottom:12px">@foreach ($row['resume']->analysis['skills'] ?? [] as $skill)<span class="chip">{{ $skill }}</span>@endforeach</div>
            @if (isset($row['resume']->analysis['experience_years']))<p>Kinh nghiệm: {{ $row['resume']->analysis['experience_years'] }} năm</p>@endif
            @foreach (['experience' => 'Kinh nghiệm', 'education' => 'Học vấn', 'award' => 'Giải thưởng', 'language' => 'Ngoại ngữ'] as $kind => $heading)
                @php($items = $entries->where('kind', $kind))
                @if ($items->isNotEmpty())
                    <h3 style="margin-top:14px">{{ $heading }}</h3>
                    @foreach ($items as $entry)
                        @php($d = $entry->data)
                        <p><b>{{ $d['title'] ?? $d['level'] ?? $d['name'] ?? '' }}</b> {{ isset($d['company']) ? '· ' . $d['company'] : '' }}{{ isset($d['institution']) ? '· ' . $d['institution'] : '' }}</p>
                    @endforeach
                @endif
            @endforeach
            <p class="muted" style="font-size:.85rem">Thông tin liên hệ chỉ hiện khi ứng viên nộp đơn vào tin của bạn.</p>
        </div>
    </div>
    <div>
        <div class="card">
            <h2>Mời ứng tuyển</h2>
            @if ($row['application_id'])
                <p>Ứng viên đã nộp đơn cho tin này.</p>
                <a class="btn block" href="{{ route('employer.applications.show', $row['application_id']) }}">Xem đơn ứng tuyển</a>
            @elseif ($row['invited_at'])
                <p class="muted">Đã gửi lời mời lúc {{ \Illuminate\Support\Carbon::parse($row['invited_at'])->vn()->format('H:i d/m/Y') }}. Ứng viên nhận được thông báo và tin nhắn.</p>
            @else
                <form method="post" action="{{ route('employer.jobs.candidates.invite', [$job, $u]) }}">
                    @csrf
                    <div class="field">
                        <label for="message">Lời nhắn</label>
                        <textarea id="message" name="message" maxlength="2000">Chào {{ $u->name }}, chúng tôi thấy hồ sơ của bạn phù hợp với vị trí {{ $job->title }} và mong bạn ứng tuyển.</textarea>
                    </div>
                    <button class="btn block" type="submit">Gửi lời mời</button>
                </form>
                <p class="muted" style="font-size:.85rem; margin-top:10px">Ứng viên nhận thông báo trên app và tin nhắn để trả lời bạn.</p>
            @endif
        </div>
    </div>
</div>
@endsection
