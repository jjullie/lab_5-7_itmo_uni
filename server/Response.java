package server;

import client.CommandWrapper;

import java.io.Serializable;


///Класс server.Response для передачи ответов от сервера
public class Response implements Serializable {
    private Object data;
    private String status;

    public Response(Object data){
        this.data = data;
        this.status = "OK";
    }

    public Response(String error){
        this.data = error;
        this.status = "ERROR";
    }

    public String getStatus() { return  status; }
    public Object getData() { return data; }
}
