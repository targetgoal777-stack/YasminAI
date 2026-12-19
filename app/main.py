from rich.console import Console
from rich.panel import Panel
from rich.prompt import Prompt

console = Console()

def main():
    console.print(
        Panel(
            "[bold cyan]YasminAI[/bold cyan]\n"
            "[green]Your Personal AI Assistant[/green]\n"
            "Hindi + English",
            title="Welcome"
        )
    )

    while True:
        message = Prompt.ask("[bold cyan]You[/bold cyan]")

        if message.lower() in ["exit", "quit", "bye"]:
            console.print("[yellow]YasminAI stopped.[/yellow]")
            break

        console.print(
            f"[green]YasminAI:[/green] You said: {message}"
        )

if __name__ == "__main__":
    main()
