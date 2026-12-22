export function Logo({ className = "" }: { className?: string }) {
  return (
    <span className={`font-display leading-none tracking-tight text-ink ${className}`} role="img" aria-label="setz">
      set<svg viewBox="16 22 68 60" aria-hidden="true" className="ml-[.02em] inline-block h-[.5em] w-[.57em] fill-primary"><path d="M22 22H80L48 60H84L16 82L48 38H26Z" /></svg>
    </span>
  );
}
