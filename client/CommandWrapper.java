package client;

import CommandsProvider.Command;

import java.io.Serializable;

/// поддержкой сериализации и хранения данных
/// обертка для команды
public class CommandWrapper implements Serializable, Comparable<CommandWrapper>, Command {
    private static final long serialVersionUID = 1L;
    private String commandName;
    private Object data;
    private Object[] args;
    private String userName;
    private String passwordHash;
    private String salt;

    public CommandWrapper(String commandName, String[] args, Object data,
                          String userName, String passwordHash, String salt){
        this.commandName = commandName;
        this.args = args;
        this.data = data;
        this.userName = userName;
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    public String getCommandName() { return  commandName; }
    public Object[] getArgs() { return  args; }
    public Object getData(){ return data; }
    public String getUserName() { return userName; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt(){ return  salt; }

    @Override
    public int compareTo(CommandWrapper o) {
        return this.commandName.compareTo(o.getCommandName());
    }

    @Override
    public String execute(Object[] args, Object data) {
        return "";
    }

    @Override
    public String getDescription() {
        return "Command wrapper for " + commandName;
    }
}
