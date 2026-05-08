package com.example.budgetpro_fyp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment

class ResourceFragment : Fragment() {

    data class ResourceItem(
        val cardId: Int,
        val title: String,
        val author: String,
        val link: String
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_resource, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupArrowButtons(view)
        setupResourceCards(view)
    }

    private fun setupArrowButtons(view: View) {
        val hsvArticle = view.findViewById<HorizontalScrollView>(R.id.hsvArticleResources)
        val hsvVideo = view.findViewById<HorizontalScrollView>(R.id.hsvVideoResources)
        val hsvResearch = view.findViewById<HorizontalScrollView>(R.id.hsvResearchResources)

        view.findViewById<TextView>(R.id.btnArticleLeft).setOnClickListener {
            hsvArticle.smoothScrollBy(-260, 0)
        }

        view.findViewById<TextView>(R.id.btnArticleRight).setOnClickListener {
            hsvArticle.smoothScrollBy(260, 0)
        }

        view.findViewById<TextView>(R.id.btnVideosLeft).setOnClickListener {
            hsvVideo.smoothScrollBy(-260, 0)
        }

        view.findViewById<TextView>(R.id.btnVideosRight).setOnClickListener {
            hsvVideo.smoothScrollBy(260, 0)
        }

        view.findViewById<TextView>(R.id.btnResearchLeft).setOnClickListener {
            hsvResearch.smoothScrollBy(-260, 0)
        }

        view.findViewById<TextView>(R.id.btnResearchRight).setOnClickListener {
            hsvResearch.smoothScrollBy(260, 0)
        }
    }

    private fun setupResourceCards(view: View) {
        val resources = listOf(
            ResourceItem(
                R.id.cardArticle1,
                "What Is Personal Finance, and Why Is It Important?",
                "By Will Kenton",
                "https://www.investopedia.com/terms/p/personalfinance.asp"
            ),
            ResourceItem(
                R.id.cardArticle2,
                "Steps to Personal Financial Management",
                "By HSBC",
                "https://www.hsbc.com.vn/en-vn/investments/financial-planning/personal-financial-management/"
            ),
            ResourceItem(
                R.id.cardArticle3,
                "A Beginner's Guide to Personal Financial Planning",
                "By Manulife Malaysia",
                "https://www.manulife.com.my/en/individual/knowledge/a-beginners-guide-to-personal-financial-planning.html"
            ),
            ResourceItem(
                R.id.cardVideo1,
                "How To Manage Your Money Like The 1%",
                "By Mark Tilbury",
                "https://www.youtube.com/watch?v=QThz1B8SHmc"
            ),
            ResourceItem(
                R.id.cardVideo2,
                "These Are The Steps To Manage Your Money | Personal Finance Basics",
                "By The Wealth Workshop",
                "https://www.youtube.com/watch?v=UcAY6qRHlw0"
            ),
            ResourceItem(
                R.id.cardVideo3,
                "Personal Finance for Young People in One Minute",
                "By One Minute Economics",
                "https://www.youtube.com/watch?v=MchMAAyGFoc"
            ),
            ResourceItem(
                R.id.cardResearch1,
                "Determinants of personal financial management practices among Malaysian youth",
                "By Rudy Ansar, Brahim Chekima, Suddin Lada, Ming Fook Lim, Mohamed Bouteraa",
                "https://archive.aessweb.com/index.php/5002/article/download/4931/7812"
            ),
            ResourceItem(
                R.id.cardResearch2,
                "Factors Affecting Personal Financial Management Behaviour among Youth in Malaysia",
                "By Aflah Isa, NurulAshikin Romli, Nur Hafizah Azizan, Siti Noorsiah Jamaludin",
                "https://rsisinternational.org/journals/ijriss/articles/factors-affecting-personal-financial-management-behaviour-among-youth-in-malaysia/"
            ),
            ResourceItem(
                R.id.cardResearch3,
                "Factors Influencing Financial Management Behavior among Millennials in Malaysia",
                "By Lee Wei Hun, Liew Jun Cong, Tan Qiao Xuan, K. Rajesp",
                "https://karyailham.com.my/index.php/jarmm/article/download/29/47"
            )
        )

        resources.forEach { resource ->
            val cardView = view.findViewById<View>(resource.cardId)

            cardView.findViewById<TextView>(R.id.tvResourceCardTitle).text = resource.title
            cardView.findViewById<TextView>(R.id.tvResourceAuthor).text = resource.author

            cardView.setOnClickListener {
                openLink(resource.link)
            }
        }
    }

    private fun openLink(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}
