package br.com.exemplo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.quarkus.runtime.annotations.RegisterForReflection;
import java.util.ArrayList;
import java.util.List;

@RegisterForReflection
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Resource<T> {
    private T data;
    private List<Link> links;

    public Resource() {
        this.links = new ArrayList<>();
    }

    public Resource(T data) {
        this.data = data;
        this.links = new ArrayList<>();
    }

    public Resource(T data, List<Link> links) {
        this.data = data;
        this.links = links != null ? links : new ArrayList<>();
    }

    public void addLink(Link link) {
        if (this.links == null) {
            this.links = new ArrayList<>();
        }
        this.links.add(link);
    }

    public void addLink(String href, String rel) {
        addLink(new Link(href, rel));
    }

    public void addLink(String href, String rel, String method) {
        addLink(new Link(href, rel, method));
    }

    public void addLink(String href, String rel, String method, String type) {
        addLink(new Link(href, rel, method, type));
    }

    // Getters e Setters
    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }
}
