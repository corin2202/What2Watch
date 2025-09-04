import pandas as pd
import faiss
from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
from sentence_transformers import SentenceTransformer


# model that turns prompts into vectors for movie suggestions
model = SentenceTransformer("nomic-ai/nomic-embed-text-v1", trust_remote_code=True)


app = Flask(__name__)
CORS(app)


# creates a "prompt" (text representation to be encoded by model)
# by just combining all the relevant text fields
def create_prompt(row):
    prompt = f"""
Title: {row["title"]},
Genre: {row["genre"]},
Overview: {row["overview"]},
Release date: {row["release_date"]},
Rating: {row["vote_average"]}
"""
    return prompt


df = pd.read_csv('top10K-TMDB-movies.csv')

df["prompt"] = df.apply(create_prompt, axis=1)


# creates a list of weights associated with each movie in the review list
# this is used to lean suggestions to higher rated reviewed movies
def calcWeights(movies):
    total = 0
    weights = []
    for movie in movies:
        total += movie["reviewRating"]
    
    for movie in movies:
        weights.append(movie["reviewRating"] / total)

    return weights



# 
def recommendForReviewed(movies, index):
    
    orderedWeights = calcWeights(movies)

    embeddings = []
    original_ids = []
    for movie in movies:
        embedding = model.encode(movie["prompt"])
        embeddings.append(embedding)
        original_ids.append(movie["id"])

    embeddings = np.vstack(embeddings)

    # creates an average vector for the whole list of reviewed movies
    # suggested movies will match to all of the reviewed movies
    avg_embedding = np.average(embeddings, weights = orderedWeights, axis=0).astype("float32")

    # retrieves 20 + len(movies) most similar vectors
    D, I = index.search(avg_embedding.reshape(1,-1), 20 + len(movies))
    matching_rows = df.iloc[I.flatten()]


    # removes the same suggested movies
    ids = []
    for index, row in matching_rows.iterrows():
        # only add new movies to id list
        if row["id"] not in original_ids:
            ids.append(row["id"])

    return ids


# receives a movie, returns the most similar one
def recommend(movie, index):
    embedding = np.array(model.encode(movie["prompt"]), dtype = "float32")

    D, I = index.search(embedding.reshape(1,-1), 5)
    

    matching_rows = df.iloc[I.flatten()]

    highest_rated = matching_rows.iloc[0]

    for index, row in matching_rows.iterrows():
       
        # if movie reappears in match, change highest rated to current row
        if highest_rated["title"] == movie["title"]:
            highest_rated = row

        if row["vote_average"] > highest_rated["vote_average"]:
            highest_rated = row

    """
    print("Highest rated one: ")

    print(highest_rated["prompt"])

    """
    return highest_rated["id"]
        

# tmdb id map for genres
GENRE_MAP = {
    28 : "Action",
    12 : "Adventure",
    16 : "Animation",
    35 : "Comedy",
    80 : "Crime",
    99 : "Documentary",
    18 : "Drama",
    10751 : "Family",
    14 : "Fantasy",
    36 : "History",
    27 : "Horror",
    10402 : "Music",
    9648 : "Mystery",
    10749 : "Romance",
    878 : "Science Fiction",
    10770 : "TV Movie",
    53 : "Thriller",
    10752 : "War",
    37 : "Western"}




def map_genreid_to_genre(movie):
    genres = []
    for genreid in movie["genre_ids"]:
        genres.append(GENRE_MAP[genreid])

    movie['genre'] = ",".join(genres)
    movie['vote_average'] = round(movie['vote_average'], 2)


# endpoint for the home screen
# receives a users reviewed movies, calcs an avg weighted vector for all of them
# returns a list to recommend

@app.route("/sendreviewed", methods = ["POST"])
def sendReviewRecs():

    index = faiss.read_index("index")

    movies = request.json

    for movie in movies:
        map_genreid_to_genre(movie)
        movie["prompt"] = create_prompt(movie)

    
    ids = recommendForReviewed(movies = movies, index = index)
    return jsonify(ids)



# endpoint for tinder swiping part of app
# receives a movie (match), suggests a similar one 
@app.route("/sendlist", methods = ["POST"])
def submit():
  
 
    index = faiss.read_index("index")

    movie = request.json
    map_genreid_to_genre(movie)
    movie["prompt"] = create_prompt(movie)
    movie_id = recommend(movie, index)
    print(f"Received movie: {movie["title"]}, {movie["id"]}, Sending movie: {movie_id}")
    return jsonify(movie_id)


if __name__ == '__main__':
    # run app in debug mode on port 5000
    app.run(host="0.0.0.0", debug=True, port=5000)