import { useEffect, useState } from "react";

const easeOutCubic = (t) => 1 - Math.pow(1 - t, 3);

/**
 * លូតលេខពី 0 ទៅដល់តម្លៃពិត (target)
 * - ចាប់ផ្តើមពី 0 រាល់ពេល target ប្តូរ
 * - បើអ្នកប្រើបើក "reduce motion" ក្នុង OS នឹងបង្ហាញតម្លៃភ្លាមៗ
 */
export function useCountUp(target, { duration = 1200, delay = 0 } = {}) {
  const end = Number.isFinite(Number(target)) ? Number(target) : 0;
  const [value, setValue] = useState(0);

  useEffect(() => {
    const reduceMotion =
      typeof window !== "undefined" &&
      window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
    if (reduceMotion || end === 0) {
      setValue(end);
      return undefined;
    }
    setValue(0);
    let frame;
    let start;
    const step = (now) => {
      if (start === undefined) start = now;
      const progress = Math.min((now - start) / duration, 1);
      setValue(end * easeOutCubic(progress));
      if (progress < 1) frame = requestAnimationFrame(step);
      else setValue(end);
    };
    const timer = setTimeout(() => {
      frame = requestAnimationFrame(step);
    }, delay);
    return () => {
      clearTimeout(timer);
      if (frame) cancelAnimationFrame(frame);
    };
  }, [end, duration, delay]);

  return value;
}

/** <CountUp value={1250} format={money} />  ឬ  <CountUp value={12} /> */
export default function CountUp({
  value,
  format = (n) => Math.round(n).toLocaleString("en-US"),
  duration,
  delay,
}) {
  const current = useCountUp(value, { duration, delay });
  return <>{format(current)}</>;
}

/** របារ progress ដែលលូតពី 0% ទៅ percent */
export function GrowBar({ percent = 0, delay = 150, duration = 1200 }) {
  const [width, setWidth] = useState(0);
  useEffect(() => {
    const timer = setTimeout(() => setWidth(percent), delay);
    return () => clearTimeout(timer);
  }, [percent, delay]);
  return (
    <span
      style={{
        width: `${width}%`,
        transition: `width ${duration}ms cubic-bezier(0.22, 1, 0.36, 1)`,
      }}
    />
  );
}
