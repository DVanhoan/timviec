@extends('layouts.app')
@section('title', 'Tài khoản')
@section('content')
@php($roles = ['candidate' => 'Ứng viên', 'employer' => 'Nhà tuyển dụng', 'admin' => 'Quản trị'])
<div class="page-head"><div><h1>Tài khoản</h1><p>Khoá tài khoản sẽ thu hồi phiên đăng nhập trên app và web</p></div></div>
<form class="filters" method="get">
    <div class="field"><label for="q">Tìm kiếm</label><input id="q" type="search" name="q" value="{{ request('q') }}" placeholder="Tên hoặc email"></div>
    <div class="field">
        <label for="role">Vai trò</label>
        <select id="role" name="role"><option value="">Tất cả</option>@foreach ($roles as $k => $v)<option value="{{ $k }}" @selected(request('role') === $k)>{{ $v }}</option>@endforeach</select>
    </div>
    <div class="field">
        <label for="status">Trạng thái</label>
        <select id="status" name="status"><option value="">Tất cả</option><option value="active" @selected(request('status') === 'active')>Hoạt động</option><option value="locked" @selected(request('status') === 'locked')>Đã khoá</option></select>
    </div>
    <button class="btn ghost" type="submit">Lọc</button>
</form>
<div class="card">
    <div class="table-wrap"><table>
        <thead><tr><th>Tên</th><th>Email</th><th>Vai trò</th><th>Trạng thái</th><th>Ngày tạo</th><th></th></tr></thead>
        <tbody>
        @forelse ($users as $u)
            <tr>
                <td>{{ $u->name }}</td>
                <td>{{ $u->email }}</td>
                <td><span class="badge gray">{{ $roles[$u->role] ?? $u->role }}</span></td>
                <td>@if ($u->is_active)<span class="badge green">Hoạt động</span>@else<span class="badge red">Đã khoá</span>@endif</td>
                <td class="num">{{ $u->created_at->vn()->format('d/m/Y') }}</td>
                <td>
                    @if ($u->id !== auth()->id())
                        <form method="post" action="{{ route('admin.users.toggle', $u) }}" @if ($u->is_active) onsubmit="return confirm('Khoá tài khoản này?')" @endif>
                            @csrf<button class="btn {{ $u->is_active ? 'danger' : 'secondary' }} sm" type="submit">{{ $u->is_active ? 'Khoá' : 'Mở khoá' }}</button>
                        </form>
                    @endif
                </td>
            </tr>
        @empty
            <tr><td colspan="6" class="empty">Không có tài khoản phù hợp.</td></tr>
        @endforelse
        </tbody>
    </table></div>
    {{ $users->links() }}
</div>
@endsection
