package ru.proga.common.network;

import ru.proga.utility.Route;

import java.io.Serializable;
import java.util.Collection;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private String message;
    private Collection<Route> collection;
    private Boolean success;

    public Response() {
    }

    public Response(String message) {
        this.message = message;
    }

    public Response(boolean success) {
        this.success = success;
    }

    public Response(String message, Collection<Route> collection) {
        this.message = message;
        this.collection = collection;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Collection<Route> getCollection() {
        return collection;
    }

    public void setCollection(Collection<Route> collection) {
        this.collection = collection;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }
}
