from kivy.app import App
from kivy.metrics import dp
from kivy.core.window import Window
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.label import Label
from kivy.uix.button import Button
from kivy.uix.textinput import TextInput
from kivy.uix.scrollview import ScrollView
from kivy.graphics import Color, RoundedRectangle

Window.clearcolor = (0.035, 0.045, 0.075, 1)

class Bubble(BoxLayout):
    def __init__(self, message, user=False, **kwargs):
        super().__init__(orientation="vertical", size_hint_y=None,
                         padding=dp(12), **kwargs)
        self.height = dp(65)
        with self.canvas.before:
            Color(*( (0.12, 0.28, 0.48, 1) if user
                     else (0.11, 0.14, 0.22, 1) ))
            self.bg = RoundedRectangle(
                pos=self.pos, size=self.size, radius=[dp(14)]
            )
        self.bind(pos=self.update_bg, size=self.update_bg)

        label = Label(
            text=message,
            color=(1, 1, 1, 1),
            font_size="15sp",
            halign="left",
            valign="middle",
            size_hint_y=None
        )
        label.bind(
            width=lambda obj, val: setattr(obj, "text_size", (val, None)),
            texture_size=lambda obj, val: setattr(obj, "height", val[1] + dp(8))
        )
        self.add_widget(label)

    def update_bg(self, *args):
        self.bg.pos = self.pos
        self.bg.size = self.size

class YasminAI(App):
    def build(self):
        root = BoxLayout(orientation="vertical", padding=dp(14), spacing=dp(12))

        header = BoxLayout(size_hint_y=None, height=dp(65))
        header.add_widget(Label(
            text="[b]YasminAI[/b]\n[color=66D9EF]PERSONAL AI ASSISTANT[/color]",
            markup=True, font_size="19sp", halign="left"
        ))
        root.add_widget(header)

        self.scroll = ScrollView()
        self.messages = BoxLayout(
            orientation="vertical", spacing=dp(10), size_hint_y=None
        )
        self.messages.bind(minimum_height=self.messages.setter("height"))
        self.scroll.add_widget(self.messages)
        root.add_widget(self.scroll)

        self.add_message(
            "Namaste! Main YasminAI hoon. Aap mujhse Hindi ya English mein baat kar sakte hain."
        )

        bottom = BoxLayout(size_hint_y=None, height=dp(55), spacing=dp(8))

        self.entry = TextInput(
            hint_text="Message YasminAI...",
            multiline=False,
            size_hint_x=0.78,
            background_color=(0.10, 0.13, 0.20, 1),
            foreground_color=(1, 1, 1, 1),
            hint_text_color=(0.6, 0.65, 0.75, 1),
            padding=dp(12)
        )
        self.entry.bind(on_text_validate=self.send_message)

        send = Button(
            text="SEND",
            size_hint_x=0.22,
            background_normal="",
            background_color=(0.12, 0.55, 0.85, 1)
        )
        send.bind(on_release=self.send_message)

        bottom.add_widget(self.entry)
        bottom.add_widget(send)
        root.add_widget(bottom)

        return root

    def add_message(self, text, user=False):
        bubble = Bubble(text, user=user)
        self.messages.add_widget(bubble)
        self.scroll.scroll_y = 0

    def send_message(self, *args):
        message = self.entry.text.strip()
        if not message:
            return

        self.add_message("You: " + message, user=True)
        self.entry.text = ""

        self.add_message(
            "Abhi main demo mode mein hoon. Real AI connection agle phase mein add hoga."
        )

if __name__ == "__main__":
    YasminAI().run()
