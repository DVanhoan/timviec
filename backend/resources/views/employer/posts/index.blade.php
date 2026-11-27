@extends('layouts.app')
@section('title', 'Cộng đồng')
@section('content')
<div class="page-head"><div><h1>Cộng đồng</h1><p>Bài viết của công ty hiển thị trong mục Cộng đồng trên ứng dụng ứng viên</p></div></div>
<div class="grid grid-3">
    <div class="span-2">
        @forelse ($posts as $post)
            <div class="card">
                <div class="row spread">
                    <h2><a href="{{ route('employer.posts.show', $post->id) }}">{{ $post->title }}</a></h2>
                    <small>{{ \Illuminate\Support\Carbon::parse($post->created_at)->vn()->format('d/m/Y H:i') }}</small>
                </div>
                <p class="pre">{{ \Illuminate\Support\Str::limit($post->body, 280) }}</p>
                @if ($post->image)<img class="post-image" src="{{ route('files.post-image', $post->id) }}" alt="">@endif
                <div class="row muted"><span>♥ {{ $post->likes_count }}</span><a href="{{ route('employer.posts.show', $post->id) }}">💬 {{ $post->comments_count }} bình luận</a></div>
            </div>
        @empty
            <div class="card empty">Chưa có bài viết nào.</div>
        @endforelse
        {{ $posts->links() }}
    </div>
    <form class="card" method="post" action="{{ route('employer.posts.store') }}" enctype="multipart/form-data">
        <h2>Bài viết mới</h2>
        @csrf
        <x-field name="title" label="Tiêu đề" required maxlength="200" />
        <x-field name="body" label="Nội dung" type="textarea" required />
        <x-field name="job_post_id" label="Gắn tin tuyển dụng" type="select" :options="['' => 'Không gắn'] + $jobs->pluck('title', 'id')->all()" />
        <div class="field"><label for="f-file">Ảnh (tuỳ chọn)</label><input id="f-file" type="file" name="file" accept="image/jpeg,image/png,image/webp"></div>
        <button class="btn block" type="submit">Đăng bài</button>
    </form>
</div>
@endsection
