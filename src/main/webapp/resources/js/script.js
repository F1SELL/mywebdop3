let currentR = 1;
let currentPoint = null;
let canvas, ctx;

function drawCoordinatePlane(currentR) {
    const width = canvas.width;
    const height = canvas.height;
    const centerX = width / 2;
    const centerY = height / 2;
    const scale = 35;

    ctx.clearRect(0, 0, width, height);
    ctx.fillStyle = '#6B6E70';
    ctx.fillRect(0, 0, width, height);

    drawArea(currentR, centerX, centerY, scale);
    drawAxes(centerX, centerY, width, height);
    drawGrid(centerX, centerY, width, height, scale);
}

function drawArea(r, centerX, centerY, scale){
    ctx.fillStyle = 'rgba(52, 152, 219, 0.3)';
    ctx.strokeStyle = '#3498db';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.rect(centerX, centerY, r * scale, -(r/2 * scale));
    ctx.fill();
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(centerX-(r*scale), centerY);
    ctx.lineTo(centerX, centerY + r*scale);
    ctx.lineTo(centerX, centerY);
    ctx.lineTo(centerX-(r/2)*scale, centerY);
    ctx.fill();
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.arc(centerX, centerY, (r/2)*scale, 0, Math.PI/2);
    ctx.fill();
    ctx.stroke();
}

function drawAxes(centerX, centerY, width, height) {
    ctx.strokeStyle = '#86C323';
    ctx.lineWidth = 2;
    ctx.fillStyle = '#86C323';
    ctx.beginPath();
    ctx.moveTo(0, centerY);
    ctx.lineTo(width, centerY);
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(centerX, 0);
    ctx.lineTo(centerX, height);
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(width, centerY);
    ctx.lineTo(width-10, centerY-5);
    ctx.lineTo(width-10, centerY+5);
    ctx.lineTo(width, centerY);
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(centerX, 0);
    ctx.lineTo(centerX+5, 10);
    ctx.lineTo(centerX-5, 10);
    ctx.lineTo(centerX, 0);
    ctx.fill();
}

function drawGrid(centerX, centerY, width, height, scale){
    ctx.strokeStyle = "#474B4F";
    ctx.lineWidth = 2;
    ctx.font = '12px Arial';
    ctx.textAlign = 'center';
    ctx.fillStyle = 'white';

    for (let i=-5; i<=5; i++){
        if (i === 0) continue;
        const x = centerX + i * scale;

        ctx.beginPath();
        ctx.moveTo(x, centerY);
        ctx.lineTo(x, centerY+5);
        ctx.stroke();

        ctx.fillText(i.toString(), x, centerY + 20);
    }

    for (let i=-5; i<=5; i++){
        if (i===0) continue;
        const y = centerY - i*scale;

        ctx.beginPath();
        ctx.moveTo(centerX, y);
        ctx.lineTo(centerX-5,y);
        ctx.lineTo(centerX+5, y);
        ctx.stroke()

        ctx.fillText(i.toString(), centerX-20, y+5);
    }

    ctx.fillText('X', width - 15, centerY - 10);
    ctx.fillText('Y', centerX + 10, 15);
    ctx.fillText('0', centerX - 12, centerY + 15);

}

function drawPoint(x, y, isHit){
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const scale = 35;
    const canvasX = centerX + x * scale;
    const canvasY = centerY - y * scale;
    currentPoint = {x, y, isHit};
    ctx.fillStyle = isHit ? "#00FF7F" : "#DC143C";
    ctx.lineWidth=1;
    ctx.beginPath();
    ctx.moveTo(canvasX, canvasY);
    ctx.arc(canvasX, canvasY, 3, 0, 2*Math.PI);
    ctx.strokeStyle = isHit ? "#61892F" : "#DC143C";
    ctx.stroke();
    ctx.fill();
}
function clearPoint() {
    currentPoint = null;
    drawCoordinatePlane(currentR);
}



function handleRedraw(data) {
    if (data.status === "success") {
        setTimeout(function() {
            const hiddenField = document.querySelector("[id$='hiddenRValue']");
            if (hiddenField) {
                currentR = parseFloat(hiddenField.value);
                drawCoordinatePlane(currentR);
            }
        }, 50);
    }
}
function showNotification(message) {
    const container = document.getElementById('notification-container');
    const messageElement = document.getElementById('notification-message');
    messageElement.textContent = message;
    container.style.display = 'flex';
}
function drawNewPoint(){
    const status = document.getElementById("status").value === 'success';
    if (status){
        const x = parseFloat(document.getElementById("lastX").value);
        const y = parseFloat(document.getElementById("lastY").value);
        const r = parseFloat(document.getElementById("lastR").value);
        const hit = document.getElementById("lastHit").value === 'true';

        currentR = r;
        clearPoint();
        drawCoordinatePlane(currentR);
        drawPoint(x,y,hit);
    }
    else{
        showNotification(document.getElementById("status").value);
    }
}

function scheduleUpdate() {
    // Ждем 300 миллисекунд. Этой паузы должно хватить, чтобы
    // реактивная операция на сервере завершилась и обновила бин.
    // Вы можете подобрать это значение.
    setTimeout(function() {
        // Вызываем нашу невидимую p:remoteCommand по имени
        updateUIAndDrawPoint();
    }, 300);
}

document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById("input-form");
    const yInput = document.getElementById("y-input");
    const yButtons = document.getElementById("y-buttons");
    const resultsBody = document.getElementById("results-body");

    canvas = document.getElementById("coordinate-plane");
    ctx = canvas.getContext("2d");
    const hits = ["hit-sound1", "hit-sound2", "hit-sound3"];
    const misses = ["miss-sound1", "miss-sound2", "miss-sound3"];

    const isBlocked = localStorage.getItem('rateLimitBlocked');
    const blockUntil = localStorage.getItem('rateLimitUntil');

    if (isBlocked && Date.now() < parseInt(blockUntil)) {
        const remainingSeconds = Math.ceil((parseInt(blockUntil) - Date.now()) / 1000);
        handleRateLimitError(remainingSeconds, true);
    }

    let currentR = 1;
    let currentPoint = null;



    const serverData = window.serverData;
    window.serverData = null;

    if (serverData && serverData.action === "showPoint") {
        setTimeout(() => {
            drawPointFromServerData(serverData);
        }, 200);
    }

    if (serverData && serverData.action === "error") {
        showNotification(serverData.errorMessage);
    }




    function drawPointFromServerData(serverData) {

        const x = parseFloat(serverData.pointToShow.x);
        const y = parseFloat(serverData.pointToShow.y);
        const r = parseFloat(serverData.pointToShow.r);
        const hit = serverData.pointToShow.hit === true;

        if (!isNaN(x) && !isNaN(y) && !isNaN(r)) {
            if (r !== currentR) {
                currentR = r;
                drawCoordinatePlane(currentR);
            }
            clearPoint(currentPoint);
            drawPoint(x, y, hit);

        }
    }
       yInput.addEventListener('input', function(){
        validateYField(this.value);
      });

    function validateYField(data) {
        const value = data.trim();
        const errorElement = document.getElementById('error-message');
        if (value === '') {
            showError(yInput, errorElement, 'Y должно быть числом');
            return false;
        }
        if (!/^-?\d*\.?\d+([eE][-+]?\d+)?$/.test(value)) {
            showError(yInput, errorElement, 'Y должно быть числом');
            return false;
        }

        const numberValue = parseFloat(value);

        if (isNaN(numberValue) || !isFinite(numberValue)) {
            showError(yInput, errorElement, 'Y должно быть корректным числом');
            return false;
        }

        if (numberValue <= -3 || numberValue >= 3) {
            showError(yInput, errorElement, 'Y должно быть от -3 до 3');
            return false;
        }

        showSuccess(yInput, errorElement);
        return true;
    }

    function showError(input, errorElement, message) {
        input.style.borderColor = 'red';
        errorElement.textContent = message;
    }

    function showSuccess(input, errorElement) {
        input.style.borderColor = '#6B6E70';
        errorElement.textContent = '';
    }



    function hideNotification() {
        const container = document.getElementById('notification-container');
        container.style.display = 'none';
    }

    function getRandomElement(array) {
        const randomIndex = Math.floor(Math.random() * array.length);
        return array[randomIndex];
    }

    document.getElementById('notification-close').addEventListener('click', hideNotification);
    document.getElementById('notification-container').addEventListener('click', function(event) {
        if (event.target === this) {
            hideNotification();
        }
    });

    drawCoordinatePlane(currentR);

    canvas.addEventListener('click', function(event) {

        const rect = canvas.getBoundingClientRect();
        const clickX = event.clientX - rect.left;
        const clickY = event.clientY - rect.top;

        const mathX = convertToMathX(clickX);
        const mathY = convertToMathY(clickY);

        if (!currentR) {
            showNotification("Сначала установите радиус R");
            return;
        }

        if (setFormValues(mathX, mathY, currentR)){
            document.querySelector('[id$="input-form"] button[type="submit"]').click();
        }
    });

    function convertToMathX(canvasX) {
        const centerX = canvas.width / 2;
        const scale = 35;
        return (canvasX - centerX) / scale;
    }

    function convertToMathY(canvasY) {
        const centerY = canvas.height / 2;
        const scale = 35;
        return (centerY - canvasY) / scale;
    }

    function setFormValues(x, y, r) {
        if (x >= -5 && x <= 3){
            const validXValues = [-5, -4, -3, -2, -1, 0, 1, 2, 3];
            const closestX = validXValues.reduce((prev, curr) => {
                return Math.abs(curr - x) < Math.abs(prev - x) ? curr : prev;
            });
            const rRadio = document.querySelector(`input[name="x"][value="${closestX}"]`);

            if (rRadio) {
                rRadio.checked = true;
            }
            //document.querySelector('select[name="r"]').value = r;
            document.getElementById('y-input').value = y;
            return true;
        }
        else {
            showNotification("X coordinate must be between -5 and 3");
            return false;
        }


    }


});