package CommandsProvider;

public interface Command {
    String execute(Object[] args, Object data);

    String getDescription();

}
