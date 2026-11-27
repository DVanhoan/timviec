@extends('layouts.app')
@section('title', $post->title)
@section('content')
<div class="page-head">
    <div><h1>{{ $post->title }}</h1><p>{{ \Illuminate\Support\Carbon::parse($post->created_at)->vn()->format('d/m/Y H:i') }} · ♥ {{ $post->likes_count }} · 💬 {{ $post->comments_count }}</p></div>
    <div class="row">
        <a class="btn ghost" href="{{ route('employer.posts.index') }}">← Cộng đồng</a>
        <form class="inline" method="post" action="{{ route('employer.posts.destroy', $post->id) }}" onsubmit="return confirm('Xoá bài viết này cùng toàn bộ bình luận?')">
            @csrf @method('delete')<button class="btn danger" type="submit">Xoá bài</button>
        </form>
    </div>
</div>
<div class="card">
    <p class="pre">{{ $post->body }}</p>
    @if ($post->image)<img class="post-image" src="{{ route('files.post-image', $post->id) }}" alt="">@endif
</div>
<div class="card">
    <h2>Bình luận</h2>
    <form method="post" action="{{ route('employer.posts.comment', $post->id) }}" style="margin-bottom:16px">
        @csrf
        <x-field name="body" label="Trả lời" type="textarea" required maxlength="3000" />
        <button class="btn" type="submit">Gửi bình luận</button>
    </form>
    @forelse ($comments as $comment)
        <div style="border-top:1px solid var(--border); padding:10px 0">
            <b>{{ $comment->author_name }}</b> <small>{{ \Illuminate\Support\Carbon::parse($comment->created_at)->vn()->format('d/m/Y H:i') }}</small>
            <p class="pre" style="margin:4px 0 0">{{ $comment->body }}</p>
        </div>
    @empty
        <p class="muted">Chưa có bình luận.</p>
    @endforelse
    {{ $comments->links() }}
</div>
@endsection
