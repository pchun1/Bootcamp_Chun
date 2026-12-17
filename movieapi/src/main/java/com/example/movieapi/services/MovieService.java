package com.example.movieapi.services;

import com.example.movieapi.entities.Movie;
import com.example.movieapi.repositories.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {
    //Services uses the repository, so the repository is a dependency
    //Dependency injection
    @Autowired
    MovieRepository movieRepository;

    public List<Movie> getAllMovies(){
        List<Movie> movies = movieRepository.findAll();

        return movies;
    }
}
