The messiest entry I've written was entry 3 in DECISIONS.md. This entry is both lacking and overabundant at the same time.
To summarize, in this entry alone, I've packed several task at the same time: 
- In the original grid I gave zoo, the place where guard was standing is denoted by the color orange, and since in level one there is no guard, I ask Zoo to change the orange cell to floor cell
- Modify Guard.java and explains how the Guard work.
- Explain how the span-of-vision works and how to trigger the guard to moving.
- Re-draw the grid in level 2 and ask Zoo to refactor it.

Normally, when writing the prompt, the user should focus on what the task the prompt should be solving. For example, in my case, I should only pick one. The most sensible one was the first task that I asked, since it deals with the leftover faulty behaviours before moving on tasks in level two. However, in this prompt, I've made the wrong decision and instead pack a lot of tasks in one place. This is the reason why Zoo was thinking for 45 minutes before it gave me back what I ask it, which is the "overabundant" part and what's called over-loading.

The "lacking" part was that my description was very vague and ambiguous.
Take example from the very own prompt I wrote:
" For level 2, we don’t need to deal with the wandered, but we need to deal with the guard. In the Guard.java file, modify the code regarding the following rule of the guard.java: It stands still, if nothing triggers it. The condition when it’s trigger is either: The player touches the key. The player appears in the span-of-vision of the guard. The span-of-vision logic works the same as the Wanderer. "
 - I expect Zoo to read the Wanderer.java to figure out itself how the span-of-vision rule works, instead of asking it directly.
 - Other than that, what happens with the "trigger"?
 - What do I mean in stand still and then followed by trigger?
I did not realize it at first, only when Zoo was running for too long did I realize my wording was confusing.

Due to packing too many in one, Zoo Code have probably have to much to dealt with and encountered a runtime error. Zoo Code usually just check compile error, and obviously cannot see the GUI. So that's why when I asked it about the error, it did not catch it at first, not until I pasted the error and pinpoint it the place where I think there's an error and told it's probably a runtime error, does it actually find out and fix it. The only reason why I caught the error is that I don't 100% believe what Zoo confirmed and I run the test myself before moving on to the next prompts.

This is what after the reprompt:

```
    Wanderer wanderer = logic.getWanderer();
        if (wanderer != null) {
            long total = wanderer.getFireIntervalMs();
            long remaining = wanderer.getBulletCooldownMs();
            double frac = total > 0 ? (double) remaining / total : 0.0;
            String label = String.format("Bullet revival %.1f/%.1f s",
                    remaining / 1000.0, total / 1000.0);
            g.setColor(HUD_TEXT_COLOR);
            g.drawString(label, barX, y);
            y += 14;
            drawBar(g, barX, y, barW, BAR_HEIGHT, frac, REVIVAL_COLOR);
            y += BAR_HEIGHT + BAR_GAP;
        }
```

I don't have the exact wording of the original code since it's already been altered, and I moved from the java-project repo to project-5 so I lost the conversation history, but I can describe what's wrong. Apperently, in level two, wanderer is null. That's why the line:

```
            long total = wanderer.getFireIntervalMs();
            long remaining = wanderer.getBulletCooldownMs();
```

causes the the NullPointerException error.

I resent the prompt that warn about the NullPointerException and where it causes and it runs this time.

This prompt has partly changed the way I write prompt. I have updated some new terms inside AGENTS.md to make sure Zoo Code adhere to a set of fixed rule rather than having to remind it everytimes. I used a prompt that focus on one task only, rather than spread it out, and in that prompt, I state exactly what I want rather than be ambiguous. I also learned it's very important to myself take control of the code, because if I let Zoo Code do everything, probably everything is breaking down by now due to runtime error. There's another one entry that works with the coins which causes the screen to be very laggy is another example where the fault is evident but because Zoo Code cannot see the GUI it cannot catch the error itself.