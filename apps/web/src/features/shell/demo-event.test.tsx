import { afterEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { DemoStartButton } from "./demo-start-button";

declare global {
  interface Window { gtag?: (...args: unknown[]) => void }
}

describe("trackDemoStart", () => {
  afterEach(() => { delete window.gtag; });

  it("sends one event from the button without user details and tolerates missing gtag", async () => {
    window.gtag = vi.fn();
    const onStarted = vi.fn();
    render(<DemoStartButton disabled={false} className="" onClick={async () => {}} onStarted={onStarted} />);
    const button = screen.getByRole("button", { name: "데모로 둘러보기" });
    fireEvent.click(button);
    await vi.waitFor(() => expect(window.gtag).toHaveBeenCalledOnce());
    expect(window.gtag).toHaveBeenCalledOnce();
    expect(window.gtag).toHaveBeenCalledWith("event", "demo_start");
    delete window.gtag;
    fireEvent.click(button);
    await vi.waitFor(() => expect(onStarted).toHaveBeenCalledTimes(2));
  });
});
