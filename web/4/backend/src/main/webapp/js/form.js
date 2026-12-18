class PointGraph {
    constructor(svg, form, error) {
        this.svg = svg;
        this.form = form;
        this.error = error;
        this.markers = svg.querySelector("#markers");
        this.unitsPerRadius = 100;
        this.precision = 3;
        this.markerSize = 3;
        svg.addEventListener("click", event => this.submit(event));
    }

    showRadius(radius) {
        this.radius = radius;
        this.markers.replaceChildren();
        if (!radius) return;
        for (const row of document.querySelectorAll("#results-table tbody tr")) {
            if (Number(row.dataset.r) === radius) this.drawPoint(row.dataset);
        }
    }

    drawPoint(point) {
        const scale = this.unitsPerRadius / this.radius;
        const marker = document.createElementNS(this.svg.namespaceURI, "circle");
        marker.setAttribute("cx", point.x * scale);
        marker.setAttribute("cy", -point.y * scale);
        marker.setAttribute("r", this.markerSize);
        marker.setAttribute("fill", point.hit === "true" ? "#087332" : "#c62828");
        this.markers.append(marker);
    }

    submit(event) {
        if (!this.radius) {
            this.error.textContent = "Сначала выберите R, чтобы определить координаты.";
            return;
        }
        const screen = new DOMPoint(event.clientX, event.clientY);
        const point = screen.matrixTransform(this.svg.getScreenCTM().inverse());
        const scale = this.radius / this.unitsPerRadius;
        const x = Number((point.x * scale).toFixed(this.precision));
        const y = Number((-point.y * scale).toFixed(this.precision));
        if (x < minX || x > maxX || Math.abs(y) > maxY) {
            this.error.textContent = "Точка вне допустимого диапазона X или Y.";
            return;
        }
        this.form.elements.x.value = x;
        this.form.elements.y.value = y;
        this.form.elements.r.value = this.radius;
        this.form.requestSubmit();
    }
}

const minX = -3;
const maxX = 5;
const maxY = 4;
const form = document.getElementById("point-form");
const error = document.getElementById("error-message");
const radiusButtons = form.querySelectorAll("#radii button");
const graph = new PointGraph(document.getElementById("graph"),
    document.getElementById("graph-form"), error);

function selectRadius(value) {
    form.elements.r.value = value;
    for (const button of radiusButtons) {
        button.setAttribute("aria-pressed", String(Number(button.value) === Number(value)));
    }
    graph.showRadius(Number(value));
}

function validationError() {
    const text = form.elements.x.value.trim().replace(",", ".");
    const decimal = /^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/;
    if (!decimal.test(text) || Number(text) < minX || Number(text) > maxX) {
        return "Введите X от −3 до 5.";
    }
    if (!form.querySelector('input[name="y"]:checked')) return "Выберите хотя бы одно значение Y.";
    if (!form.elements.r.value) return "Выберите радиус R.";
    return "";
}

for (const button of radiusButtons) {
    button.addEventListener("click", () => {
        selectRadius(button.value);
        error.textContent = "";
    });
}
form.addEventListener("input", () => { error.textContent = ""; });
form.addEventListener("submit", event => {
    error.textContent = validationError();
    if (error.textContent) event.preventDefault();
});
selectRadius(form.elements.r.value);
