const form = document.getElementById("point-form");
const yInput = document.getElementById("y");
const errorMessage = document.getElementById("error-message");
const canvas = document.getElementById("graph");
const ctx = canvas.getContext("2d");
const centerX = canvas.width / 2;
const centerY = canvas.height / 2;
const resultsBody = document.getElementById("results-body");
const rInput = document.getElementById("r");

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


function drawRectangle(r, scale) {
  const left = toCanvasX(-r, scale);
  const top = toCanvasY(0, scale);

  const width = r * scale;
  const height = r / 2 * scale;

  ctx.fillRect(left, top, width, height);
}


function drawTriangle(r, scale) {
  ctx.beginPath();

  ctx.moveTo(toCanvasX(0, scale), toCanvasY(0, scale));

  ctx.lineTo(toCanvasX(r / 2, scale), toCanvasY(0, scale));

  ctx.lineTo(toCanvasX(0, scale), toCanvasY(-r, scale));

  ctx.closePath();
  ctx.fill();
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

const xInput = document.getElementById("x");

form.addEventListener("submit", async function (event) {
  event.preventDefault();

  errorMessage.textContent = "";

  const xText = xInput.value.trim().replace(",", ".");
  const yText = yInput.value;

  if (xText === "" || !Number.isFinite(Number(xText))) {
    errorMessage.textContent = "X должен быть числом.";
    return;
  }

  const x = Number(xText);
  const y = Number(yText);

  if (x < -3 || x > 5) {
    errorMessage.textContent = "X должен быть от -3 до 5.";
    return;
  }

  if (yText === "" || !Number.isInteger(y) ||
      y < -4 || y > 4) {
    errorMessage.textContent = "Выберите корректный Y.";
    return;
  }

  if (rInput.value === "") {
    errorMessage.textContent = "Выберите R.";
    return;
  }

  const selectedR = Number(rInput.value);

  try {
    const response = await fetch("/api/results", {
      method: "POST",

      headers: {
        "Content-Type": "application/x-www-form-urlencoded"
      },

      body: new URLSearchParams({
        x: x,
        y: y,
        r: selectedR
      })
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.error || "Ошибка сервера");
    }

    drawGraph(selectedR);
    drawPoint(x, y, selectedR, data.result.hit);

    showHistory(data.history);

  } catch (error) {
    errorMessage.textContent = error.message;
    console.error(error);
  }
});

function formatServerTime(time) {
  if (!time) return "—";
  return time.replace("T", " ").split(".")[0];
}

function addResultToTable(result) {
  const row = document.createElement("tr");

  const values = [
    result.x,
    result.y,
    result.r,
    result.hit ? "Попадание" : "Промах",
    formatServerTime(result.time),
    (result.executionTimeNs / 1_000_000).toFixed(3) + " мс"
  ];

  values.forEach(function (value) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.appendChild(cell);
  });

  resultsBody.appendChild(row);
}

function showHistory(history) {
  resultsBody.innerHTML = "";

  history.forEach(function (result) {
    addResultToTable(result);
  });
}

async function loadHistory() {
  try {
    const response = await fetch("/api/check");

    if (!response.ok) {
      throw new Error("Не удалось загрузить историю");
    }

    const data = await response.json();
    showHistory(data.history);

  } catch (error) {
    console.error(error);
    errorMessage.textContent = error.message;
  }
}

loadHistory();





