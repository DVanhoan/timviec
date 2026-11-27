@extends('layouts.app')
@section('title', 'Kiểm duyệt')
@section('content')
<div class="page-head"><div><h1>Kiểm duyệt cộng đồng</h1><p>Xoá bài viết hoặc bình luận vi phạm</p></div></div>
<div class="grid grid-3">
    <div class="span-2">
        <h2>Bài viết</h2>
        @forelse ($posts as $post)
            <div class="card">
                <div class="row spread">
                    <div><b>{{ $post->title }}</b><br><small>{{ $post->author_name }} · {{ \Illuminate\Support\Carbon::parse($post->created_at)->vn()->format('d/m/Y H:i') }} · ♥ {{ $post->likes_count }} · 💬 {{ $post->comments_count }}</small></div>
                    <form method="post" action="{{ route('admin.posts.destroy', $post->id) }}" onsubmit="return confirm('Xoá bài viết này?')">
                        @csrf @method('delete')<button class="btn danger sm" type="submit">Xoá</button>
                    </form>
                </div>
                <p class="pre" style="margin-top:8px">{{ \Illuminate\Support\Str::limit($post->body, 400) }}</p>
                @if ($post->image)<img class="post-image" src="{{ route('files.post-image', $post->id) }}" alt="">@endif
            </div>
        @empty
            <div class="card empty">Chưa có bài viết.</div>
        @endforelse
        {{ $posts->links() }}
    </div>
    <div>
        <h2>Bình luận mới nhất</h2>
        <div class="card">
            @forelse ($comments as $comment)
                <div style="padding:8px 0; border-bottom:1px solid var(--border)">
                    <div class="row spread">
                        <small><b>{{ $comment->author_name }}</b> · {{ \Illuminate\Support\Str::limit($comment->post_title, 30) }}</small>
                        <form method="post" action="{{ route('admin.comments.destroy', $comment->id) }}" onsubmit="return confirm('Xoá bình luận này?')">
                            @csrf @method('delete')<button class="btn danger sm" type="submit">Xoá</button>
                        </form>
                    </div>
                    <p class="pre" style="margin:4px 0 0">{{ $comment->body }}</p>
                </div>
            @empty
                <p class="muted">Chưa có bình luận.</p>
            @endforelse
        </div>
    </div>
</div>
@endsection
