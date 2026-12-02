const form = document.getElementById("point-form");
const xInput = document.getElementById("x");
const yInput = document.getElementById("y");
const rInput = document.getElementById("r");
const errorMessage = document.getElementById("error-message");
const canvas = document.getElementById("graph");
const context = canvas.getContext("2d");
const center = canvas.width / 2;
const decimalPattern = /^[+-]?(?:\d+(?:[.,]\d*)?|[.,]\d+)$/;

function numberFrom(input) {
    const text = input.value.trim();
    return decimalPattern.test(text) ? Number(text.replace(",", ".")) : NaN;
}

function validRadius() {
    const radius = numberFrom(rInput);
    return rInput.value.trim() !== "" && Number.isFinite(radius)
        && radius >= 1 && radius <= 4;
}

function validate() {
    const x = Number(xInput.value);
    const y = numberFrom(yInput);
    if (xInput.value === "" || !Number.isInteger(x) || x < -4 || x > 4) {
        return "Выберите X от -4 до 4.";
    }
    if (yInput.value.trim() === "" || !Number.isFinite(y) || y < -3 || y > 5) {
        return "Введите Y от -3 до 5.";
    }
    if (!validRadius()) {
        return "Введите R от 1 до 4.";
    }
    return "";
}

function toCanvasX(x, scale) { return center + x * scale; }
function toCanvasY(y, scale) { return center - y * scale; }

function drawGraph() {
    const radius = validRadius() ? numberFrom(rInput) : 1;
    const scale = 120 / radius;
    context.clearRect(0, 0, canvas.width, canvas.height);
    context.fillStyle = "rgba(75, 182, 239, 0.45)";

    context.fillRect(toCanvasX(0, scale), toCanvasY(radius / 2, scale),
        radius * scale, radius * scale / 2);
    context.beginPath();
    context.moveTo(toCanvasX(0, scale), toCanvasY(0, scale));
    context.lineTo(toCanvasX(radius / 2, scale), toCanvasY(0, scale));
    context.lineTo(toCanvasX(0, scale), toCanvasY(-radius, scale));
    context.closePath();
    context.fill();
    context.beginPath();
    context.moveTo(center, center);
    context.lineTo(center - radius * scale, center);
    context.arc(center, center, radius * scale, Math.PI, Math.PI * 1.5);
    context.closePath();
    context.fill();

    context.strokeStyle = "#222";
    context.beginPath();
    context.moveTo(20, center);
    context.lineTo(canvas.width - 20, center);
    context.moveTo(center, canvas.height - 20);
    context.lineTo(center, 20);
    context.stroke();
    context.fillStyle = "#222";
    context.fillText("X", canvas.width - 18, center - 8);
    context.fillText("Y", center + 8, 18);
    const marks = [
        [-radius, "-R"], [-radius / 2, "-R/2"],
        [radius / 2, "R/2"], [radius, "R"]
    ];
    for (const [value, label] of marks) {
        const x = toCanvasX(value, scale);
        const y = toCanvasY(value, scale);
        context.beginPath();
        context.moveTo(x, center - 5);
        context.lineTo(x, center + 5);
        context.moveTo(center - 5, y);
        context.lineTo(center + 5, y);
        context.stroke();
        context.fillText(label, x - 12, center + 19);
        context.fillText(label, center + 8, y + 4);
    }

    if (!validRadius()) return;
    document.querySelectorAll("#results-table tbody tr").forEach(row => {
        if (Number(row.dataset.r) !== radius) return;
        context.beginPath();
        context.arc(toCanvasX(Number(row.dataset.x), scale),
            toCanvasY(Number(row.dataset.y), scale), 5, 0, Math.PI * 2);
        context.fillStyle = row.dataset.hit === "true" ? "green" : "red";
        context.fill();
    });
}

form.addEventListener("submit", event => {
    const error = validate();
    if (error) {
        event.preventDefault();
        errorMessage.textContent = error;
        return;
    }
    yInput.value = String(numberFrom(yInput));
    rInput.value = String(numberFrom(rInput));
    errorMessage.textContent = "";
});

canvas.addEventListener("click", event => {
    if (!validRadius()) {
        errorMessage.textContent = "Сначала задайте R, чтобы определить координаты.";
        return;
    }
    const rect = canvas.getBoundingClientRect();
    const scale = 120 / numberFrom(rInput);
    const canvasX = (event.clientX - rect.left - canvas.clientLeft)
        * canvas.width / canvas.clientWidth;
    const canvasY = (event.clientY - rect.top - canvas.clientTop)
        * canvas.height / canvas.clientHeight;
    const x = Number(((canvasX - center) / scale).toFixed(3));
    const y = Number(((center - canvasY) / scale).toFixed(3));
    if (x < -4 || x > 4 || y < -3 || y > 5) {
        errorMessage.textContent = "Точка находится вне допустимых значений X и Y.";
        return;
    }
    const url = new URL(form.action);
    url.searchParams.set("x", String(x));
    url.searchParams.set("y", String(y));
    url.searchParams.set("r", String(numberFrom(rInput)));
    url.searchParams.set("source", "graph");
    window.location.assign(url);
});

rInput.addEventListener("input", drawGraph);
for (const input of [xInput, yInput, rInput]) {
    input.addEventListener("input", () => { errorMessage.textContent = ""; });
}
drawGraph();
