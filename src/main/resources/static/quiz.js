// Quiz page: countdown timer (auto-submit), progress bar, question navigator.
(function () {
  var form = document.getElementById('quizForm');
  if (!form) return;

  var remaining = parseInt(form.dataset.seconds, 10);
  var questions = form.querySelectorAll('.question');
  var total = questions.length;
  var timerEl = document.getElementById('timer');
  var answeredEl = document.getElementById('answeredCount');
  var fillEl = document.getElementById('progressFill');
  var nav = document.getElementById('qnav');
  var submitting = false;

  // --- question navigator buttons ---
  var navButtons = [];
  questions.forEach(function (q, i) {
    var b = document.createElement('a');
    b.href = '#question-' + i;
    b.textContent = i + 1;
    nav.appendChild(b);
    navButtons.push(b);
  });

  // --- progress ---
  function updateProgress() {
    var answered = 0;
    questions.forEach(function (q, i) {
      var done = q.querySelector('input[type=radio]:checked') !== null;
      if (done) answered++;
      navButtons[i].classList.toggle('done', done);
    });
    answeredEl.textContent = answered;
    fillEl.style.width = (total ? answered * 100 / total : 0) + '%';
    return answered;
  }
  form.addEventListener('change', updateProgress);
  updateProgress();

  // --- timer ---
  function pad(n) { return n < 10 ? '0' + n : n; }
  function render() {
    timerEl.textContent = pad(Math.floor(remaining / 60)) + ':' + pad(remaining % 60);
    timerEl.classList.toggle('danger', remaining <= 60);
  }
  render();
  var tick = setInterval(function () {
    remaining--;
    render();
    if (remaining <= 0) {
      clearInterval(tick);
      submitting = true;
      alert("Time is up! Your quiz is being submitted.");
      form.submit();
    }
  }, 1000);

  // --- manual submit ---
  form.addEventListener('submit', function (e) {
    if (submitting) return;
    var unanswered = total - updateProgress();
    var msg = unanswered > 0
      ? 'You have ' + unanswered + ' unanswered question(s). Submit anyway?'
      : 'Submit the quiz?';
    if (!confirm(msg)) { e.preventDefault(); return; }
    submitting = true;
  });

  // --- warn before leaving the page by accident ---
  window.addEventListener('beforeunload', function (e) {
    if (!submitting && updateProgress() > 0) { e.preventDefault(); e.returnValue = ''; }
  });
})();
