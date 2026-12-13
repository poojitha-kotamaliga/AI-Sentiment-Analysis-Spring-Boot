

async function analyzeSentiment() {

    const text = document.getElementById("text").value;
    const result = document.getElementById("result");

    if (!text.trim()) {
        result.textContent = "Please enter some text!";
        return;
    }

    result.textContent = "Analyzing sentiment...";

    try {
        const response = await fetch("/api/sentiment/analyze", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ text: text })
        });

        if (!response.ok) {
            throw new Error("Analysis failed. Status: " + response.status);
        }

        const data = await response.json();

        result.replaceChildren();

        const heading = document.createElement("h3");
        heading.textContent = "Sentiment: " + data.sentiment;

        const explanation = document.createElement("p");
        explanation.textContent = data.explanation || "";

        result.appendChild(heading);
        result.appendChild(explanation);

    } catch (error) {
        result.textContent = "Error: " + error.message;
    }
}
