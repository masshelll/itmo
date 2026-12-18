const spbForm = document.getElementById("spb-form");
const latInput = document.getElementById("latitude");
const lonInput = document.getElementById("longitude");
const spbError = document.getElementById("spb-error");
const spbSubmit = document.getElementById("spb-submit");
const spbLoading = document.getElementById("spb-loading");
const spbResultsBody = document.getElementById("spb-results-body");

const SPB_STORAGE_KEY = "spbResults";

let spbResults = [];
let mapReady = false;
let checking = false;

const map = new maplibregl.Map({
    container: "spb-map",
    style: "https://tiles.openfreemap.org/styles/liberty",
    center: [30.3158, 59.9391],
    zoom: 11,
    attributionControl: true
});

try {
    const saved = JSON.parse(
        localStorage.getItem(SPB_STORAGE_KEY) || "[]"
    );

    spbResults = Array.isArray(saved) ? saved : [];
} catch {
    spbResults = [];
}

function formatSpbDate(timestamp) {
    return new Intl.DateTimeFormat("ru-RU", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
    }).format(new Date(timestamp));
}

function addSpbRow(result) {
    const row = document.createElement("tr");

    const values = [
        result.lat,
        result.lon,
        result.status,
        formatSpbDate(result.timestamp),
        result.duration
    ];

    values.forEach(value => {
        const cell = document.createElement("td");
        cell.textContent = value ?? "—";
        row.appendChild(cell);
    });

    spbResultsBody.appendChild(row);
}

function saveSpbResult(result) {
    spbResults.push(result);
    try {
        localStorage.setItem(
            SPB_STORAGE_KEY,
            JSON.stringify(spbResults)
        );
    } catch (error) {
        console.error("Ошибка LocalStorage:", error);
    }

    addSpbRow(result);
}

spbResults.forEach(addSpbRow);

function parseSpbNumber(text) {
    const normalized = text.trim().replace(",", ".");

    if (!/^\d+(?:\.\d+)?$/.test(normalized)) {
        throw new Error("Введите корректные координаты.");
    }

    const value = Number(normalized);

    if (!Number.isFinite(value)) {
        throw new Error("Координаты должны быть числами.");
    }

    return value;
}

function validateSpbCoordinates() {
    const lat = parseSpbNumber(latInput.value);
    const lon = parseSpbNumber(lonInput.value);

    if (lat < 59.63 || lat > 60.25) {
        throw new Error(
            "Широта должна быть от 59.63 до 60.25."
        );
    }

    if (lon < 29.42 || lon > 30.76) {
        throw new Error(
            "Долгота должна быть от 29.42 до 30.76."
        );
    }

    return { lat, lon };
}

map.on("load", function () {
    try {
        const sources = map.getStyle().sources;

        const vectorSource = Object.keys(sources).find(
            key => sources[key].type === "vector"
                && (
                    key === "openmaptiles"
                    || key === "openfreemap"
                )
        );

        if (!vectorSource) {
            throw new Error(
                "Не найден источник векторных данных."
            );
        }

        map.addLayer({
            id: "spb-check-buildings",
            type: "fill",
            source: vectorSource,
            "source-layer": "building",
            paint: {
                "fill-color": "#ff0000",
                "fill-opacity": 0
            }
        });

        map.addLayer({
            id: "spb-check-water",
            type: "fill",
            source: vectorSource,
            "source-layer": "water",
            paint: {
                "fill-color": "#0000ff",
                "fill-opacity": 0
            }
        });

        map.addLayer({
            id: "spb-check-waterway",
            type: "line",
            source: vectorSource,
            "source-layer": "waterway",
            filter: [
                "in",
                ["get", "class"],
                ["literal", ["river", "canal", "stream"]]
            ],
            paint: {
                "line-color": "#0000ff",
                "line-width": 4,
                "line-opacity": 0
            }
        });

        mapReady = true;
        spbSubmit.disabled = false;

    } catch (error) {
        spbError.textContent = error.message;
    }
});

function waitForMapIdle(timeoutMs) {
    return new Promise((resolve, reject) => {
        let finished = false;

        function cleanup() {
            map.off("idle", onIdle);
            map.off("error", onError);
            clearTimeout(timer);
        }

        function finish(error) {
            if (finished) return;
            finished = true;
            cleanup();

            if (error) reject(error);
            else resolve();
        }

        function onIdle() {
            if (map.areTilesLoaded()) {
                finish(null);
            }
        }

        function onError() {
            finish(new Error(
                "Ошибка загрузки картографических данных."
            ));
        }

        const timer = setTimeout(() => {
            finish(new Error(
                "Превышено время ожидания (15 секунд)."
            ));
        }, timeoutMs);

        map.on("idle", onIdle);
        map.on("error", onError);
    });
}

function classifySpbPoint(lat, lon) {
    const point = map.project([lon, lat]);

    const features = map.queryRenderedFeatures(point, {
        layers: [
            "spb-check-buildings",
            "spb-check-water",
            "spb-check-waterway"
        ]
    });

    const isBuilding = features.some(
        feature =>
            feature.layer.id === "spb-check-buildings"
    );

    const isWaterPolygon = features.some(
        feature =>
            feature.layer.id === "spb-check-water"
    );

    const isWaterway = features.some(
        feature =>
            feature.layer.id === "spb-check-waterway"
    );

    if (isBuilding) {
        return "здание";
    }

    if (isWaterPolygon || isWaterway) {
        return "вода";
    }

    return "суша";
}


function addSpbMarker(lat, lon, status) {
    const colors = {
        "здание": "#e53935",
        "вода": "#1e88e5",
        "суша": "#43a047"
    };

    new maplibregl.Marker({
        color: colors[status]
    })
        .setLngLat([lon, lat])
        .addTo(map);
}

spbForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    if (checking || !mapReady) return;

    spbError.textContent = "";

    let coords;

    try {
        coords = validateSpbCoordinates();
    } catch (error) {
        spbError.textContent = error.message;
        return;
    }

    checking = true;
    spbSubmit.disabled = true;
    spbLoading.hidden = false;

    const start = performance.now();

    let status;
    let duration;

    try {
        map.jumpTo({
            center: [coords.lon, coords.lat],
            zoom: 17,
            pitch: 0,
            bearing: 0
        });

        const remaining = Math.max(
            1,
            15000 - (performance.now() - start)
        );

        await waitForMapIdle(remaining);

        if (!map.areTilesLoaded()) {
            throw new Error(
                "Не удалось получить данные карты."
            );
        }

        status = classifySpbPoint(
            coords.lat,
            coords.lon
        );

        addSpbMarker(coords.lat, coords.lon, status);

    } catch (error) {
        status = "ошибка";

        console.error("Ошибка проверки точки:", error);

        spbError.textContent =
            error.message ||
            "Не удалось получить картографические данные. " +
            "Проверьте подключение к интернету.";
    } finally {
        duration = Math.round(
            performance.now() - start
        );

        saveSpbResult({
            lat: coords.lat,
            lon: coords.lon,
            status: status,
            timestamp: Date.now(),
            duration: duration
        });

        checking = false;
        spbSubmit.disabled = false;
        spbLoading.hidden = true;
    }
});
