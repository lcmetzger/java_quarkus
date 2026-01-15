package br.com.exemplo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.quarkus.runtime.annotations.RegisterForReflection;
import java.util.ArrayList;
import java.util.List;

@RegisterForReflection
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PagedResponse<T> {
    private List<T> content;
    private PageInfo page;
    private List<Link> links;

    public PagedResponse() {
        this.content = new ArrayList<>();
        this.links = new ArrayList<>();
    }

    public PagedResponse(List<T> content, PageInfo page) {
        this.content = content;
        this.page = page;
        this.links = new ArrayList<>();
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
    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public PageInfo getPage() {
        return page;
    }

    public void setPage(PageInfo page) {
        this.page = page;
    }

    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }
}
