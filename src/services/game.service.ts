import { Injectable, signal, computed } from '@angular/core';

export interface Position {
  r: number;
  c: number;
}

@Injectable({
  providedIn: 'root'
})
export class GameService {
  readonly boardSize = 8;
  
  // Reactive Game State
  paths = signal<Position[][]>([[]]);
  activeKnight = signal<number>(0);

  // Computed state for the board grid (-1 = empty, 0 = Knight 1/Gold, 1 = Knight 2/Silver)
  boardState = computed(() => {
    const grid: number[][] = Array(this.boardSize).fill(null).map(() => Array(this.boardSize).fill(-1));
    const currentPaths = this.paths();
    
    currentPaths.forEach((path, knightIndex) => {
      path.forEach(pos => {
        grid[pos.r][pos.c] = knightIndex;
      });
    });
    return grid;
  });

  // Current position of the ACTIVE knight
  currentPos = computed(() => {
    const p = this.paths()[this.activeKnight()];
    return p.length > 0 ? p[p.length - 1] : null;
  });
  
  // Total moves across all knights
  totalMoves = computed(() => {
    return this.paths().reduce((acc, p) => acc + p.length, 0);
  });

  // Is tour complete (all 64 squares visited)?
  isTourComplete = computed(() => this.totalMoves() === 64);

  // Check if active knight has formed a closed loop
  isClosedTour = computed(() => {
    return this.paths().map(path => {
      if (path.length < 3) return false;
      const start = path[0];
      const end = path[path.length - 1];
      const dr = Math.abs(start.r - end.r);
      const dc = Math.abs(start.c - end.c);
      return (dr === 2 && dc === 1) || (dr === 1 && dc === 2);
    });
  });

  // Actions
  reset() {
    this.paths.set([[]]);
    this.activeKnight.set(0);
  }

  addKnight() {
    if (this.paths().length < 2) {
      this.paths.update(p => [...p, []]);
      this.activeKnight.set(1);
    }
  }

  setActiveKnight(index: number) {
    if (index >= 0 && index < this.paths().length) {
      this.activeKnight.set(index);
    }
  }

  undo() {
    const idx = this.activeKnight();
    const allPaths = this.paths();
    const currentPath = allPaths[idx];

    if (currentPath.length === 0) return;

    const newPath = currentPath.slice(0, -1);
    
    this.paths.update(p => {
      const copy = [...p];
      copy[idx] = newPath;
      return copy;
    });
  }

  moveKnight(r: number, c: number) {
    if (r < 0 || r >= this.boardSize || c < 0 || c >= this.boardSize) return;
    
    const current = this.currentPos();
    
    if (!current) {
      if (this.boardState()[r][c] === -1) {
        this.commitMove(r, c);
      }
    } else {
      if (this.isValidMove(current, { r, c })) {
        this.commitMove(r, c);
      }
    }
  }

  private commitMove(r: number, c: number) {
    const idx = this.activeKnight();
    const path = this.paths()[idx];
    const isStart = path.length > 0 && path[0].r === r && path[0].c === c;
    const occupiedBy = this.boardState()[r][c];

    if (occupiedBy !== -1 && !isStart) return;
    if (occupiedBy !== -1 && isStart && occupiedBy !== idx) return;

    const current = this.currentPos();
    if (current && current.r === r && current.c === c) return;

    this.paths.update(p => {
      const copy = [...p];
      copy[idx] = [...copy[idx], { r, c }];
      return copy;
    });
  }

  private isValidMove(from: Position, to: Position): boolean {
    const idx = this.activeKnight();
    const path = this.paths()[idx];
    const isStart = path.length > 0 && path[0].r === to.r && path[0].c === to.c;
    
    const occupiedBy = this.boardState()[to.r][to.c];

    if (occupiedBy !== -1) {
      if (occupiedBy !== idx) return false;
      if (!isStart) return false;
    }

    const dr = Math.abs(from.r - to.r);
    const dc = Math.abs(from.c - to.c);
    return (dr === 2 && dc === 1) || (dr === 1 && dc === 2);
  }

  getPossibleMoves(from: Position): Position[] {
    const moves: Position[] = [];
    const offsets = [
      [-2, -1], [-2, 1], [-1, -2], [-1, 2],
      [1, -2], [1, 2], [2, -1], [2, 1]
    ];
    
    const idx = this.activeKnight();
    const path = this.paths()[idx];
    const start = path.length > 0 ? path[0] : null;
    const grid = this.boardState();

    for (const [dr, dc] of offsets) {
      const nr = from.r + dr;
      const nc = from.c + dc;
      if (nr >= 0 && nr < this.boardSize && nc >= 0 && nc < this.boardSize) {
        const occupiedBy = grid[nr][nc];
        const isStart = start && start.r === nr && start.c === nc;
        if (occupiedBy === -1 || (occupiedBy === idx && isStart)) {
           moves.push({ r: nr, c: nc });
        }
      }
    }
    return moves;
  }

  // Warnsdorff's Heuristic Step
  autoCompleteStep() {
    const current = this.currentPos();
    if (!current) {
      // If board is empty, start at random valid corner/edge
      const r = 0, c = 0;
      if (this.boardState()[r][c] === -1) {
        this.commitMove(r, c);
      }
      return;
    }

    const moves = this.getPossibleMoves(current);
    if (moves.length === 0) return;

    const unvisitedMoves = moves.filter(m => this.boardState()[m.r][m.c] === -1);
    const candidates = unvisitedMoves.length > 0 ? unvisitedMoves : moves;

    let bestMove = candidates[0];
    let minOnward = 99;

    for (const move of candidates) {
      const onwardMoves = this.getOnwardMovesCount(move);
      if (onwardMoves < minOnward) {
        minOnward = onwardMoves;
        bestMove = move;
      }
    }

    this.commitMove(bestMove.r, bestMove.c);
  }

  private getOnwardMovesCount(from: Position): number {
    const offsets = [
      [-2, -1], [-2, 1], [-1, -2], [-1, 2],
      [1, -2], [1, 2], [2, -1], [2, 1]
    ];
    let count = 0;
    const grid = this.boardState();

    for (const [dr, dc] of offsets) {
      const nr = from.r + dr;
      const nc = from.c + dc;
      if (nr >= 0 && nr < this.boardSize && nc >= 0 && nc < this.boardSize) {
        if (grid[nr][nc] === -1) {
          count++;
        }
      }
    }
    return count;
  }
}
