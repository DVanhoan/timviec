@extends('layouts.app')
@section('title', 'Tin nhắn')
@section('content')
<div class="page-head"><div><h1>Tin nhắn</h1><p>Trao đổi với ứng viên đã ứng tuyển</p></div></div>
<div class="card chat">
    <div class="list">
        @forelse ($conversations as $c)
            <a href="{{ route('employer.conversations.show', $c->id) }}" @class(['active' => $active && $active->id === $c->id])>
                <div class="row spread"><b>{{ $c->peer['name'] ?? 'Người dùng' }}</b>@if ($c->unread_count)<span class="badge orange">{{ $c->unread_count }}</span>@endif</div>
                <div class="preview">{{ $c->last_message ? ($c->last_message->body ?? '📎 CV đính kèm') : 'Chưa có tin nhắn' }}</div>
            </a>
        @empty
            <div class="empty">Chưa có hội thoại. Mở hồ sơ ứng viên và chọn “Nhắn tin”.</div>
        @endforelse
    </div>
    <div class="thread">
        @if ($active)
            <div class="thread-head">
                <b>{{ $active->peer['name'] ?? 'Người dùng' }}</b>
                <form method="post" action="{{ route('employer.conversations.archive', $active->id) }}" onsubmit="return confirm('Ẩn hội thoại này? Hội thoại sẽ hiện lại khi có tin nhắn mới.')">
                    @csrf @method('delete')<button class="btn ghost sm" type="submit">Ẩn hội thoại</button>
                </form>
            </div>
            <div class="messages" id="messages" data-poll="{{ route('employer.conversations.poll', $active->id) }}">
                @if ($messages->isEmpty())<div class="empty">Hãy gửi lời chào đầu tiên.</div>@endif
                @include('employer.conversations._messages')
            </div>
            <form class="compose" method="post" action="{{ route('employer.conversations.send', $active->id) }}">
                @csrf
                <textarea name="body" placeholder="Nhập tin nhắn… (Enter để gửi)" maxlength="5000" required aria-label="Tin nhắn"></textarea>
                <button class="btn" type="submit">Gửi</button>
            </form>
        @else
            <div class="empty" style="margin:auto">Chọn một hội thoại để xem tin nhắn.</div>
        @endif
    </div>
</div>
@endsection
@if ($active)
    @push('scripts')<script src="{{ asset('js/chat.js') }}"></script>@endpush
@endif
