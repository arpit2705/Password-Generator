(function () {
    const canvas = document.getElementById("matrix-canvas");
    const hexGrid = document.getElementById("hex-grid");

    if (!canvas) {
        return;
    }

    const ctx = canvas.getContext("2d");
    const characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;";
    const columnWidth = 14;
    const fontSize = 13;
    let drops = [];

    function resizeCanvas() {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
        const columns = Math.floor(canvas.width / columnWidth);
        drops = new Array(columns).fill(1);
        ctx.font = `${fontSize}px JetBrains Mono`;
        ctx.textBaseline = "top";
    }

    function draw() {
        ctx.fillStyle = "rgba(0, 0, 0, 0.05)";
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        ctx.fillStyle = "#00ff41";

        for (let i = 0; i < drops.length; i += 1) {
            const char = characters.charAt(Math.floor(Math.random() * characters.length));
            const x = i * columnWidth;
            const y = drops[i] * columnWidth;
            ctx.fillText(char, x, y);

            if (y > canvas.height && Math.random() > 0.975) {
                drops[i] = 0;
            }
            drops[i] += 1;
        }
    }

    function renderHexGrid() {
        if (!hexGrid) {
            return;
        }

        hexGrid.innerHTML = `
            <svg width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <defs>
                    <pattern id="hexPattern" width="56" height="48" patternUnits="userSpaceOnUse">
                        <polygon points="28,1 55,14 55,34 28,47 1,34 1,14"
                                 fill="none" stroke="#00ff41" stroke-width="0.3" />
                    </pattern>
                </defs>
                <rect width="100%" height="100%" fill="url(#hexPattern)" />
            </svg>
        `;
    }

    window.addEventListener("resize", resizeCanvas);

    resizeCanvas();
    renderHexGrid();
    setInterval(draw, 55);
})();
