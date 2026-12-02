package com.example.miprimeraappdatospersistentes_animedex.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Transaction
import com.example.miprimeraappdatospersistentes_animedex.data.local.entity.*
import kotlinx.coroutines.flow.Flow

data class AnimeWithGenres(
    @Embedded val anime: AnimeEntity,
    @Relation(
        parentColumn = "anime_id",
        entityColumn = "genre_id",
        associateBy = Junction(
            value = AnimeGenreCrossRef::class,
            parentColumn = "anime_id",
            entityColumn = "genre_id"
        )
    )
    val genres: List<GenreEntity>
)

data class CharacterWithVoice(
    val name: String?,
    val imageUrl: String?,
    val role: String,
    val voiceActor: String?
)

@Dao
interface AnimeDao {
    @Query("SELECT * FROM anime ORDER BY rank LIMIT :limit")
    fun topAnime(limit: Int): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun byId(id: Int): Flow<AnimeEntity?>

    @Transaction
    @Query("SELECT * FROM anime WHERE anime_id = :id")
    fun detail(id: Int): Flow<AnimeWithGenres?>

    @Query("""
        SELECT * FROM anime 
        WHERE title LIKE '%' || :text || '%' AND score >= :minScore 
        ORDER BY 
          CASE WHEN :sort = 'SCORE' THEN score END DESC,
          CASE WHEN :sort = 'POPULARITY' THEN popularity END ASC,
          rank ASC
    """)
    fun search(text: String, minScore: Double, sort: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE anime_id IN (:ids) ORDER BY rank")
    fun favorites(ids: List<Int>): Flow<List<AnimeEntity>>

    @Query("""
        SELECT company.* FROM company 
        INNER JOIN anime_company ON company.company_id = anime_company.company_id 
        WHERE anime_company.anime_id = :animeId AND company.company_type = 'Studio' 
        LIMIT 1
    """)
    fun studioForAnime(animeId: Int): Flow<CompanyEntity?>

    @Query("""
        SELECT c.name, c.image_url AS imageUrl, ac.role, p.name AS voiceActor 
        FROM anime_character AS ac
        INNER JOIN character AS c ON ac.character_id = c.character_id
        LEFT JOIN character_voice_actor AS cva ON c.character_id = cva.character_id
        LEFT JOIN person AS p ON cva.person_id = p.person_id
        WHERE ac.anime_id = :animeId AND ac.role = 'Main'
    """)
    fun charactersWithVoice(animeId: Int): Flow<List<CharacterWithVoice>>

    @Query("SELECT * FROM anime WHERE title LIKE '%' || :text || '%' ORDER BY rank")
    fun searchByTitle(text: String): Flow<List<AnimeEntity>>

    @Query("""
        SELECT anime.* FROM anime 
        INNER JOIN anime_genre ON anime.anime_id = anime_genre.anime_id 
        INNER JOIN genre ON anime_genre.genre_id = genre.genre_id 
        WHERE genre.name = :genreName 
        ORDER BY rank
    """)
    fun animeByGenre(genreName: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE score >= :minScore ORDER BY rank")
    fun animeByMinScore(minScore: Double): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE type = :type ORDER BY rank")
    fun animeByType(type: String): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime WHERE episodes IS NULL ORDER BY rank")
    fun animeWithoutEpisodes(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime ORDER BY members DESC LIMIT 3")
    fun topMembersAnime(): Flow<List<AnimeEntity>>

    @Query("""
        SELECT company.* FROM company 
        INNER JOIN anime_company ON company.company_id = anime_company.company_id 
        WHERE company.company_type = 'Studio' 
        GROUP BY company.company_id 
        ORDER BY COUNT(anime_company.anime_id) DESC LIMIT 1
    """)
    fun topStudio(): Flow<CompanyEntity?>
}
