class SoundController {
  private ctx: AudioContext | null = null;
  private muted = false;

  private ensureContext(): AudioContext | null {
    if (this.muted || typeof window === 'undefined') return null;
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return null;
    if (!this.ctx) {
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  public setMuted(muted: boolean): void {
    this.muted = muted;
  }

  public isMuted(): boolean {
    return this.muted;
  }

  private playTone(freq: number, duration: number, type: OscillatorType = 'triangle', gainPeak: number = 0.08, delay: number = 0): void {
    const ctx = this.ensureContext();
    if (!ctx) return;

    const now = ctx.currentTime + delay;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);

    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.012);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + duration + 0.02);
  }

  public playCoin(): void {
    this.playTone(740, 0.09, 'sine', 0.07, 0);
    this.playTone(1046, 0.14, 'sine', 0.07, 0.06);
  }

  public playRest(): void {
    this.playTone(330, 0.16, 'sine', 0.06, 0);
    this.playTone(440, 0.22, 'sine', 0.05, 0.1);
  }

  public playDayAdvance(): void {
    this.playTone(392, 0.14, 'triangle', 0.06, 0);
    this.playTone(523.25, 0.16, 'triangle', 0.06, 0.08);
    this.playTone(659.25, 0.24, 'triangle', 0.06, 0.16);
  }

  public playBattleWin(): void {
    this.playTone(440, 0.1, 'triangle', 0.08, 0);
    this.playTone(554.37, 0.1, 'triangle', 0.08, 0.08);
    this.playTone(659.25, 0.18, 'triangle', 0.09, 0.16);
  }

  public playBattleLose(): void {
    this.playTone(220, 0.14, 'sawtooth', 0.05, 0);
    this.playTone(164.81, 0.24, 'sawtooth', 0.05, 0.11);
  }

  public playClick(): void {
    this.playTone(520, 0.05, 'sine', 0.04, 0);
  }
}

export const soundFx = new SoundController();
