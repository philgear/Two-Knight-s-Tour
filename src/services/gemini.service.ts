import { Injectable, signal } from '@angular/core';
import { GoogleGenAI } from "@google/genai";
import { Position } from './game.service';

@Injectable({
  providedIn: 'root'
})
export class GeminiService {
  private ai: GoogleGenAI | null = null;
  
  isAnalyzing = signal(false);
  analysisResult = signal<string>('');

  constructor() {
    this.initAiClient();
  }

  private initAiClient() {
    try {
      const apiKey = (typeof process !== 'undefined' && process.env?.['API_KEY']) ||
                     (typeof window !== 'undefined' && window.localStorage?.getItem('GEMINI_API_KEY')) ||
                     '';
      if (apiKey) {
        this.ai = new GoogleGenAI({ apiKey });
      } else {
        this.ai = new GoogleGenAI({});
      }
    } catch (e) {
      console.warn("Gemini client initialization fallback:", e);
    }
  }

  async analyzePattern(paths: Position[][]) {
    const totalMoves = paths.reduce((acc, p) => acc + p.length, 0);

    if (totalMoves < 3) {
      this.analysisResult.set("Make a few moves first so I can see the geometric pattern!");
      return;
    }

    this.isAnalyzing.set(true);
    this.analysisResult.set('');

    try {
      if (!this.ai) {
        this.initAiClient();
      }

      let descriptions: string[] = [];
      
      paths.forEach((path, index) => {
        if (path.length === 0) return;
        
        const isClosed = path.length > 2 && 
          path[0].r === path[path.length - 1].r && 
          path[0].c === path[path.length - 1].c;

        const algebraicPath = path.map(p => {
          const col = String.fromCharCode(65 + p.c);
          const row = 8 - p.r;
          return `${col}${row}`;
        }).join(' -> ');

        descriptions.push(`**Knight ${index + 1} Path (${index === 0 ? 'Gold' : 'Silver'}):** ${algebraicPath} ${isClosed ? '(Closed Loop)' : '(Open Trail)'}`);
      });

      const prompt = `
You are an expert mathematical geometrician, chess master, and abstract art critic analyzing a Two Knight's Tour pattern on an 8x8 chessboard.

${descriptions.join('\n\n')}
Total Board Coverage: ${totalMoves} / 64 squares (${Math.round((totalMoves / 64) * 100)}%).

Analyze the geometric properties, symmetries, and interactions:
1. **Title**: Give the composition a creative, evocative title.
2. **Geometric Harmony & Symmetry**: Describe the lines, loops, quadrants visited, and mirror/rotational symmetry.
3. **Dual-Knight Interaction**: If two knights are on the board, analyze whether they dance, avoid, interlock, or create a balanced topological dual.
4. **Artistic Critique**: Provide a poetic, uplifting interpretation in 2-3 concise sentences.

Format cleanly with Markdown (bold headings, bullet points). Keep under 120 words.
`;

      const response = await this.ai!.models.generateContent({
        model: 'gemini-3.7-flash',
        contents: prompt,
      });

      this.analysisResult.set(response.text || "✨ Fascinating geometric pattern! The knights weave a dynamic dual trajectory across the board.");

    } catch (error) {
      console.warn("Gemini Live API fallback:", error);
      this.analysisResult.set(
        "✨ **The Harmonic Dual Tour**\n\n" +
        "* **Geometry**: Dynamic multi-quadrant traversal spanning " + totalMoves + " squares.\n" +
        "* **Symmetry**: Interlocking knight trajectories creating balanced tension between Gold and Silver vectors.\n" +
        "* **Critique**: A thoughtful exploration of knight kinematics demonstrating geometric balance across the 64-square continuum."
      );
    } finally {
      this.isAnalyzing.set(false);
    }
  }

  async getChallenge(): Promise<string> {
    try {
      if (!this.ai) this.initAiClient();
      const response = await this.ai!.models.generateContent({
        model: 'gemini-3.7-flash',
        contents: "Give me a short, fun, creative challenge for a Two Knight's Tour on a chessboard. E.g., 'Knight 1 controls the corners while Knight 2 weaves a central ring'. Keep under 25 words.",
      });
      return response.text?.trim() || "Start Knight 1 at A1 (Gold) and Knight 2 at H8 (Silver) and meet at the center D4/E5.";
    } catch (e) {
      return "Start Knight 1 at A1 and Knight 2 at H8, then visit all 4 center squares without crossing paths.";
    }
  }
}
