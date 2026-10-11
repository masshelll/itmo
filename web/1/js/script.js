const form = document.getElementById("point-form");
const yInput = document.getElementById("y");
const errorMessage = document.getElementById("error-message");
const rButtons = document.querySelectorAll(".r-button");
const canvas = document.getElementById("graph");
const ctx = canvas.getContext("2d");
const centerX = canvas.width / 2;
const centerY = canvas.height / 2;
const resultsBody = document.getElementById("results-body");
let selectedR = null;
let results = [];

rButtons.forEach(function (button) {
  button.addEventListener("click", function () {
    selectedR = Number(button.dataset.r);

    rButtons.forEach(function (item) {
      item.classList.remove("selected");
    });

    button.classList.add("selected");
  });
});

let lastValidY = "";

yInput.addEventListener("input", function () {
  const value = yInput.value;

  const isValidFormat = /^-?\d*([.,]\d*)?$/.test(value);

  if (isValidFormat) {
    lastValidY = value;
  } else {
    yInput.value = lastValidY;
  }
});

function isHit(x, y, r) {
  const circle = x >= 0 && y >= 0 && x * x + y * y <= r * r;
  const triangle = x <= 0 && y >= 0 && y <= x + r;
  const rectangle = x >= -r / 2 && x <= 0 && y >= -r && y <= 0;
  return circle || triangle || rectangle;
}

function toCanvasX(x, scale) {
  return centerX + x * scale;
}

function toCanvasY(y, scale) {
  return centerY - y * scale;
}


function drawGraph(r) {
  const scale = 120 / r;

  ctx.clearRect(0, 0, canvas.width, canvas.height);

  drawArea(r, scale);
  drawAxes(r, scale);
}


function drawArea(r, scale) {
  ctx.fillStyle = "rgba(75, 182, 239, 0.45)";

  drawTriangle(r, scale);
  drawRectangle(r, scale);
  drawQuarterCircle(r, scale);
}


function drawTriangle(r, scale) {
  ctx.beginPath();

  ctx.moveTo(
    toCanvasX(-r, scale),
    toCanvasY(0, scale)
  );

  ctx.lineTo(
    toCanvasX(0, scale),
    toCanvasY(0, scale)
  );

  ctx.lineTo(
    toCanvasX(0, scale),
    toCanvasY(r, scale)
  );

  ctx.closePath();
  ctx.fill();
}


function drawRectangle(r, scale) {
  const left = toCanvasX(-r / 2, scale);
  const top = toCanvasY(0, scale);

  const width = r / 2 * scale;
  const height = r * scale;

  ctx.fillRect(left, top, width, height);
}


function drawQuarterCircle(r, scale) {
  const radius = r * scale;

  ctx.beginPath();

  ctx.moveTo(centerX, centerY);
  ctx.lineTo(centerX + radius, centerY);

  ctx.arc(
    centerX,
    centerY,
    radius,
    0,
    -Math.PI / 2,
    true
  );

  ctx.closePath();
  ctx.fill();
}

function drawAxes(r, scale) {
  ctx.strokeStyle = "#222";
  ctx.fillStyle = "#222";
  ctx.lineWidth = 1;

  drawXAxis();
  drawYAxis();
  drawMarks(r, scale);
}


function drawXAxis() {
  ctx.beginPath();

  ctx.moveTo(20, centerY);
  ctx.lineTo(canvas.width - 20, centerY);

  ctx.stroke();

  ctx.beginPath();
  ctx.moveTo(canvas.width - 20, centerY);
  ctx.lineTo(canvas.width - 30, centerY - 5);
  ctx.lineTo(canvas.width - 30, centerY + 5);
  ctx.closePath();
  ctx.fill();

  ctx.fillText("X", canvas.width - 15, centerY - 10);
}


function drawYAxis() {
  ctx.beginPath();

  ctx.moveTo(centerX, canvas.height - 20);
  ctx.lineTo(centerX, 20);

  ctx.stroke();

  ctx.beginPath();
  ctx.moveTo(centerX, 20);
  ctx.lineTo(centerX - 5, 30);
  ctx.lineTo(centerX + 5, 30);
  ctx.closePath();
  ctx.fill();

  ctx.fillText("Y", centerX + 10, 20);
}


function drawMarks(r, scale) {
  const values = [
    { value: -r, label: "-R" },
    { value: -r / 2, label: "-R/2" },
    { value: r / 2, label: "R/2" },
    { value: r, label: "R" }
  ];

  ctx.font = "14px Arial";

  values.forEach(function (item) {
    const x = toCanvasX(item.value, scale);

    ctx.beginPath();
    ctx.moveTo(x, centerY - 5);
    ctx.lineTo(x, centerY + 5);
    ctx.stroke();

    ctx.fillText(item.label, x - 12, centerY + 20);
  });

  values.forEach(function (item) {
    const y = toCanvasY(item.value, scale);

    ctx.beginPath();
    ctx.moveTo(centerX - 5, y);
    ctx.lineTo(centerX + 5, y);
    ctx.stroke();

    ctx.fillText(item.label, centerX + 8, y + 5);
  });
}
drawGraph(1);

function drawPoint(x, y, r, hit) {
  const scale = 120 / r;

  const canvasX = toCanvasX(x, scale);
  const canvasY = toCanvasY(y, scale);

  ctx.beginPath();

  ctx.arc(
    canvasX,
    canvasY,
    5,
    0,
    2 * Math.PI
  );

  if (hit) {
    ctx.fillStyle = "green";
  } else {
    ctx.fillStyle = "red";
  }

  ctx.fill();
}

function formatDate(timestamp) {
  return new Intl.DateTimeFormat("ru-RU", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
  }).format(new Date(timestamp));
}

function addResultToTable(x, y, r, hit, timestamp) {
  const row = document.createElement("tr");

  const xCell = document.createElement("td");
  const yCell = document.createElement("td");
  const rCell = document.createElement("td");
  const hitCell = document.createElement("td");
  const timeCell = document.createElement("td");

  xCell.textContent = x;
  yCell.textContent = y;
  rCell.textContent = r;

  if (hit) {
    hitCell.textContent = "Попадание";
  } else {
    hitCell.textContent = "Промах";
  }

  timeCell.textContent = formatDate(timestamp);

  row.appendChild(xCell);
  row.appendChild(yCell);
  row.appendChild(rCell);
  row.appendChild(hitCell);
  row.appendChild(timeCell);

  resultsBody.appendChild(row);
}

form.addEventListener("submit", function (event) {
  event.preventDefault();

  errorMessage.textContent = "";

  const selectedX = document.querySelector('input[name="x"]:checked');

  if (selectedX === null) {
    errorMessage.textContent = "Выберите значение X.";
    return;
  }

  const yText = yInput.value.trim();

  if (yText === "" || yText === "-" || yText === "." || yText === ",") {
    errorMessage.textContent = "Введите значение Y.";
    return;
  }

  const y = Number(yText.replace(",", "."));

  if (!Number.isFinite(y)) {
    errorMessage.textContent = "Y должен быть числом.";
    return;
  }

  if (y <= -5 || y >= 5) {
    errorMessage.textContent = "Y должен находиться в диапазоне от -5 до 5, не включая границы.";
    return;
  }

  if (selectedR === null) {
    errorMessage.textContent = "Выберите значение R.";
    return;
  }

  const x = Number(selectedX.value);
  const hit = isHit(x, y, selectedR);

  drawGraph(selectedR);
  drawPoint(x, y, selectedR, hit);
  const timestamp = Date.now();
  addResultToTable(x, y, selectedR, hit, timestamp);

  const result = {
    x: x,
    y: y,
    r: selectedR,
    hit: hit,
    timestamp: Date.now()
  };
  results.push(result);
  localStorage.setItem("results", JSON.stringify(results)
  );

  console.log("X:", x);
  console.log("Y:", y);
  console.log("R:", selectedR);
  console.log("Попадание:", hit);
});

function loadResults() {
  const savedResults = localStorage.getItem("results");

  if (savedResults !== null) {
    results = JSON.parse(savedResults);
  }
}

function showSavedResults() {
  results.forEach(function (result) {
    addResultToTable(
      result.x,
      result.y,
      result.r,
      result.hit,
      result.timestamp
    );
  });
}
loadResults();
showSavedResults();




