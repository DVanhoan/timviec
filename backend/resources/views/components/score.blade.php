@props(['value'])
@if ($value === null)
    <span class="muted">—</span>
@else
    <div class="score" title="Điểm xếp hạng AI, không phải xác suất trúng tuyển">
        <span class="bar"><i style="width: {{ max(0, min(100, (float) $value)) }}%"></i></span>
        <b>{{ rtrim(rtrim(number_format((float) $value, 1), '0'), '.') }}</b>
    </div>
@endif
