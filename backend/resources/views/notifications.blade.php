@extends('layouts.app')
@section('title', 'Thông báo')
@section('content')
<div class="page-head">
    <div><h1>Thông báo</h1></div>
    <form method="post" action="{{ route('notifications.read-all') }}">@csrf<button class="btn ghost" type="submit">Đánh dấu tất cả đã đọc</button></form>
</div>
<div class="card">
    @forelse ($notifications as $n)
        <a href="{{ route('notifications.open', $n) }}" style="display:block; padding:12px 0; border-bottom:1px solid var(--border); color:var(--ink)">
            <div class="row spread">
                <b>@if (!$n->read_at)<span class="badge orange">Mới</span> @endif{{ $n->title }}</b>
                <small>{{ $n->created_at->vn()->format('d/m/Y H:i') }}</small>
            </div>
            <div class="muted">{{ $n->body }}</div>
        </a>
    @empty
        <div class="empty">Không có thông báo.</div>
    @endforelse
    {{ $notifications->links() }}
</div>
@endsection
