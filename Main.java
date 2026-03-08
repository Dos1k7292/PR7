import java.util.*;

interface ICommand{
    void execute();
    void undo();
}

class Light{
    void on(){System.out.println("Light ON");}
    void off(){System.out.println("Light OFF");}
}

class TV{
    void on(){System.out.println("TV ON");}
    void off(){System.out.println("TV OFF");}
}

class AC{
    void on(){System.out.println("AC ON");}
    void off(){System.out.println("AC OFF");}
}

class LightOn implements ICommand{
    Light d;
    LightOn(Light d){this.d=d;}
    public void execute(){d.on();}
    public void undo(){d.off();}
}

class LightOff implements ICommand{
    Light d;
    LightOff(Light d){this.d=d;}
    public void execute(){d.off();}
    public void undo(){d.on();}
}

class TVOn implements ICommand{
    TV d;
    TVOn(TV d){this.d=d;}
    public void execute(){d.on();}
    public void undo(){d.off();}
}

class TVOff implements ICommand{
    TV d;
    TVOff(TV d){this.d=d;}
    public void execute(){d.off();}
    public void undo(){d.on();}
}

class ACOn implements ICommand{
    AC d;
    ACOn(AC d){this.d=d;}
    public void execute(){d.on();}
    public void undo(){d.off();}
}

class ACOff implements ICommand{
    AC d;
    ACOff(AC d){this.d=d;}
    public void execute(){d.off();}
    public void undo(){d.on();}
}

class MacroCommand implements ICommand{
    ICommand[] commands;
    MacroCommand(ICommand[] commands){this.commands=commands;}
    public void execute(){
        for(ICommand c:commands)c.execute();
    }
    public void undo(){
        for(int i=commands.length-1;i>=0;i--)commands[i].undo();
    }
}

class RemoteControl{
    Map<Integer,ICommand> slots=new HashMap<>();
    Stack<ICommand> undo=new Stack<>();
    Stack<ICommand> redo=new Stack<>();

    void setCommand(int slot,ICommand cmd){
        slots.put(slot,cmd);
    }

    void press(int slot){
        ICommand cmd=slots.get(slot);
        if(cmd==null){
            System.out.println("No command");
            return;
        }
        cmd.execute();
        undo.push(cmd);
        redo.clear();
    }

    void undo(){
        if(undo.empty())return;
        ICommand c=undo.pop();
        c.undo();
        redo.push(c);
    }

    void redo(){
        if(redo.empty())return;
        ICommand c=redo.pop();
        c.execute();
        undo.push(c);
    }
}

abstract class ReportGenerator{

    final void generate(){
        load();
        format();
        if(customerWantsSave())save();
    }

    void load(){System.out.println("Loading data");}

    abstract void format();

    void save(){System.out.println("Saving report");}

    boolean customerWantsSave(){return true;}
}

class PdfReport extends ReportGenerator{
    void format(){System.out.println("PDF format");}
}

class ExcelReport extends ReportGenerator{
    void format(){System.out.println("Excel format");}
    void save(){System.out.println("Saving Excel file");}
}

class HtmlReport extends ReportGenerator{
    void format(){System.out.println("HTML format");}
}

interface IMediator{
    void send(String channel,String msg,User sender);
    void join(String channel,User user);
    void leave(String channel,User user);
}

class ChannelMediator implements IMediator{

    Map<String,List<User>> channels=new HashMap<>();

    public void join(String channel,User user){
        channels.putIfAbsent(channel,new ArrayList<>());
        channels.get(channel).add(user);
        for(User u:channels.get(channel))if(u!=user)u.receive(channel,user.name+" joined");
    }

    public void leave(String channel,User user){
        if(!channels.containsKey(channel))return;
        channels.get(channel).remove(user);
        for(User u:channels.get(channel))u.receive(channel,user.name+" left");
    }

    public void send(String channel,String msg,User sender){
        if(!channels.containsKey(channel)){
            System.out.println("Channel not found");
            return;
        }
        if(!channels.get(channel).contains(sender)){
            System.out.println("User not in channel");
            return;
        }
        for(User u:channels.get(channel))if(u!=sender)u.receive(channel,sender.name+": "+msg);
    }
}

class User{
    String name;
    IMediator m;

    User(String name,IMediator m){
        this.name=name;
        this.m=m;
    }

    void send(String channel,String msg){
        m.send(channel,msg,this);
    }

    void receive(String channel,String msg){
        System.out.println("["+channel+"] "+name+" <- "+msg);
    }

    void join(String channel){
        m.join(channel,this);
    }

    void leave(String channel){
        m.leave(channel,this);
    }
}

public class Main{

    public static void main(String[] args){

        Light light=new Light();
        TV tv=new TV();
        AC ac=new AC();

        RemoteControl remote=new RemoteControl();

        remote.setCommand(1,new LightOn(light));
        remote.setCommand(2,new TVOn(tv));
        remote.setCommand(3,new ACOn(ac));

        ICommand macro=new MacroCommand(new ICommand[]{
                new LightOn(light),
                new TVOn(tv),
                new ACOn(ac)
        });

        remote.setCommand(4,macro);

        remote.press(1);
        remote.press(2);
        remote.undo();
        remote.redo();
        remote.press(4);

        ReportGenerator pdf=new PdfReport();
        ReportGenerator excel=new ExcelReport();
        ReportGenerator html=new HtmlReport();

        pdf.generate();
        excel.generate();
        html.generate();

        ChannelMediator chat=new ChannelMediator();

        User a=new User("Ali",chat);
        User b=new User("Aruzhan",chat);
        User c=new User("Dias",chat);

        a.join("general");
        b.join("general");
        c.join("games");

        a.send("general","Hello");
        b.send("general","Hi");
        c.join("general");
        c.send("general","Hey");
    }
}
