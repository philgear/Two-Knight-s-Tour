<div align="center">
<img width="1200" height="475" alt="Two Knight's Tour Banner" src="https://github.com/user-attachments/assets/0aa67016-6eaf-458a-adb2-6e31a0763ed6" />

# Two Knight's Tour: Pattern Explorer

**Interactive chessboard to create, visualize, and analyze Two Knight's Tour patterns with AI-driven artistic interpretation.**

[View in AI Studio](https://ai.studio/apps/drive/1nlSX20ZexHwtB5bYL-9h0XYXbHndjmt2)
</div>

---

## Overview

A sophisticated web-based implementation of the classic Knight's Tour puzzle, enhanced with dual-knight coordination and generative AI analysis. This project allows users to explore the mathematical beauty of knight movements on a 64-square chessboard while leveraging Google Gemini to interpret the resulting geometric patterns.

## Features

- 🏇 **Dual Knight Coordination:** Manage two independent knights (Gold and Silver) to complete the tour together.
- 🎨 **Aesthetic Design:** A sleek, dark-themed interface with Marble & Gold accents, optimized for focus.
- 🤖 **AI-Powered Analyst:** Integrated with Gemini to analyze the geometric properties of your paths and offer creative artistic interpretations.
- 🎯 **Dynamic Challenges:** Request AI-generated challenges to test your strategic thinking and spatial planning.
- 📊 **Real-time Tracking:** Live statistics on tour completion, remaining squares, and move history in algebraic notation (e.g., A8 -> B6).
- 💡 **Smart Assistance:** "Auto Step" functionality to help find valid moves when exploring complex patterns.

## Tech Stack

- **Framework:** [Angular 21](https://angular.dev/) (Standalone Components, Signals)
- **Styling:** [Tailwind CSS](https://tailwindcss.com/)
- **AI Engine:** [Google Gemini](https://ai.google.dev/) (`@google/genai`)
- **State Management:** Reactive programming with Signals & RxJS
- **Typography:** Raleway (Google Fonts)

## Getting Started

### Prerequisites

- **Node.js:** Latest LTS version.
- **Gemini API Key:** Obtain one from the [Google AI Studio](https://aistudio.google.com/).

### Local Development

1. **Clone the repository:**
   ```bash
   git clone [repository-url]
   cd two-knights-tour
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Configure API Key:**
   Set up your Gemini API key in your environment. The application expects an `API_KEY` environment variable.
   
   *Note: If running in AI Studio, this is typically handled via the secrets/environment configuration.*

4. **Launch the application:**
   ```bash
   npm run dev
   ```

5. **Open your browser:**
   Navigate to `http://localhost:4200` to start your tour.

## How to Play

1. **Start the Tour:** Click any square on the board to place your first knight.
2. **Move:** Click the highlighted squares to move the active knight according to chess rules (L-shape).
3. **Switch Knights:** Use the "Knight 1" and "Knight 2" buttons to toggle control.
4. **Coordinate:** Aim to visit every square on the 8x8 board exactly once between both knights.
5. **Analyze:** Once you've created a path, click **Interpret Pattern** to get an AI analysis of your tour's geometry.
6. **Reset/Undo:** Use the control panel to backtrack or start a fresh exploration.

---
*Created as an exploration of mathematics, geometry, and generative AI.*
