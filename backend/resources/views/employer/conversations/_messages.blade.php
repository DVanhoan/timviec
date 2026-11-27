@foreach ($messages as $m)
    <div class="msg {{ $m->user_id === auth()->id() ? 'mine' : '' }}" data-id="{{ $m->id }}">
        @if ($m->body)<div class="pre">{{ $m->body }}</div>@endif
        @if ($m->resume_id)
            <div>📎 <a href="{{ route('employer.resumes.download', $m->resume_id) }}">{{ $m->resume_filename ?? 'CV' }}</a></div>
        @endif
        <time>{{ \Illuminate\Support\Carbon::parse($m->created_at)->vn()->format('H:i d/m') }}</time>
    </div>
@endforeach
