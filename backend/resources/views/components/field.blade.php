@props(['name', 'label', 'type' => 'text', 'value' => null, 'hint' => null, 'options' => null, 'required' => false])
@php($current = old($name, $value))
@php($current = is_array($current) ? implode(', ', $current) : $current)
<div class="field">
    <label for="f-{{ $name }}">{{ $label }}@if ($required) <span class="muted">*</span>@endif</label>
    @if ($type === 'textarea')
        <textarea id="f-{{ $name }}" name="{{ $name }}" @required($required) {{ $attributes }}>{{ $current }}</textarea>
    @elseif ($type === 'select')
        <select id="f-{{ $name }}" name="{{ $name }}" @required($required) {{ $attributes }}>
            @foreach ($options as $key => $text)
                <option value="{{ $key }}" @selected((string) $current === (string) $key)>{{ $text }}</option>
            @endforeach
        </select>
    @else
        <input id="f-{{ $name }}" type="{{ $type }}" name="{{ $name }}" value="{{ $type === 'password' ? '' : $current }}" @required($required) {{ $attributes }}>
    @endif
    @if ($hint)<div class="hint">{{ $hint }}</div>@endif
    @error($name)<div class="error-text">{{ $message }}</div>@enderror
</div>
