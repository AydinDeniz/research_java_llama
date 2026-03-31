// 89_ActionRecorder.java

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class ActionRecorder {
    private final List<Action> actions;
    private final Robot robot;

    public ActionRecorder() throws AWTException {
        this.actions = new ArrayList<>();
        this.robot = new Robot();
    }

    public void record() {
        KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        manager.addKeyEventDispatcher(new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                actions.add(new KeyboardAction(e.getKeyCode(), e.getID() == KeyEvent.KEY_PRESSED));
                return false;
            }
        });

        MouseListener mouseListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                actions.add(new MouseAction(e.getButton(), e.getX(), e.getY(), true));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                actions.add(new MouseAction(e.getButton(), e.getX(), e.getY(), false));
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                actions.add(new MouseAction(e.getX(), e.getY()));
            }
        };

        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent e) {
                if (e instanceof MouseEvent) {
                    mouseListener.mouseMoved((MouseEvent) e);
                }
            }
        }, AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    public void replay() {
        for (Action action : actions) {
            if (action instanceof KeyboardAction) {
                KeyboardAction keyboardAction = (KeyboardAction) action;
                if (keyboardAction.isPressed()) {
                    robot.keyPress(keyboardAction.getKeyCode());
                } else {
                    robot.keyRelease(keyboardAction.getKeyCode());
                }
            } else if (action instanceof MouseAction) {
                MouseAction mouseAction = (MouseAction) action;
                if (mouseAction.isPressed()) {
                    robot.mousePress(mouseAction.getButton());
                } else if (mouseAction.isReleased()) {
                    robot.mouseRelease(mouseAction.getButton());
                } else {
                    robot.mouseMove(mouseAction.getX(), mouseAction.getY());
                }
            }
        }
    }

    private static abstract class Action {
    }

    private static class KeyboardAction extends Action {
        private final int keyCode;
        private final boolean pressed;

        public KeyboardAction(int keyCode, boolean pressed) {
            this.keyCode = keyCode;
            this.pressed = pressed;
        }

        public int getKeyCode() {
            return keyCode;
        }

        public boolean isPressed() {
            return pressed;
        }
    }

    private static class MouseAction extends Action {
        private final int button;
        private final int x;
        private final int y;
        private final boolean pressed;
        private final boolean released;

        public MouseAction(int button, int x, int y, boolean pressed) {
            this.button = button;
            this.x = x;
            this.y = y;
            this.pressed = pressed;
            this.released = !pressed;
        }

        public MouseAction(int x, int y) {
            this.button = 0;
            this.x = x;
            this.y = y;
            this.pressed = false;
            this.released = false;
        }

        public int getButton() {
            return button;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public boolean isPressed() {
            return pressed;
        }

        public boolean isReleased() {
            return released;
        }
    }

    public static void main(String[] args) throws AWTException {
        ActionRecorder recorder = new ActionRecorder();
        recorder.record();

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        recorder.replay();
    }
}