// Polls the open conversation for new messages and appends the rendered fragment.
(function () {
  var box = document.getElementById('messages');
  if (!box) return;
  var url = box.dataset.poll;
  function lastId() {
    var items = box.querySelectorAll('[data-id]');
    return items.length ? items[items.length - 1].dataset.id : 0;
  }
  function scrollDown() { box.scrollTop = box.scrollHeight; }
  function poll() {
    fetch(url + '?after=' + lastId(), { headers: { 'X-Requested-With': 'XMLHttpRequest' }, credentials: 'same-origin' })
      .then(function (r) { return r.ok ? r.text() : ''; })
      .then(function (html) {
        if (!html.trim()) return;
        var nearBottom = box.scrollHeight - box.scrollTop - box.clientHeight < 80;
        var empty = box.querySelector('.empty');
        if (empty) empty.remove();
        box.insertAdjacentHTML('beforeend', html);
        if (nearBottom) scrollDown();
      })
      .catch(function () {});
  }
  scrollDown();
  setInterval(poll, 5000);
  var form = document.querySelector('form.compose');
  var input = form && form.querySelector('textarea');
  if (input) {
    // Enter sends, Shift+Enter adds a new line.
    input.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); if (input.value.trim()) form.submit(); }
    });
    input.focus();
  }
})();
